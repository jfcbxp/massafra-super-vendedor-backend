package com.jfcbxp.supervendedor.service.impl;

import com.jfcbxp.supervendedor.dto.response.ClienteResponse;
import com.jfcbxp.supervendedor.dto.response.PageResponse;
import com.jfcbxp.supervendedor.exeption.BusinessException;
import com.jfcbxp.supervendedor.repository.ClienteRepository;
import com.jfcbxp.supervendedor.service.ClienteService;
import com.jfcbxp.supervendedor.service.catalog.CatalogSnapshot;
import com.jfcbxp.supervendedor.service.catalog.CatalogSnapshotService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClienteServiceImpl implements ClienteService {

    private static final int MAX_PAGE_SIZE = 50;

    private final ClienteRepository repository;
    private final ModelMapper mapper;
    private final CatalogSnapshotService catalogSnapshotService;

    @Override
    public Flux<ClienteResponse> buscarCliente(String pesquisa) {
        return Mono.fromCallable(() -> repository.findByPesquisa(pesquisa))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable)
                .map(cliente -> mapper.map(cliente, ClienteResponse.class))
                .onErrorResume(DataAccessException.class, error -> Flux.defer(() ->
                        Flux.fromIterable(buscarClientesNoSnapshot(pesquisa, error).stream().limit(10).toList())
                ).subscribeOn(Schedulers.boundedElastic()));
    }

    @Override
    public Mono<PageResponse<ClienteResponse>> buscarClientePaginado(String pesquisa, int page, int size) {
        String termo = pesquisa.trim();
        if (termo.length() < 3) {
            return Mono.error(new BusinessException("Informe ao menos três caracteres para pesquisar clientes."));
        }
        if (!isValidPage(page, size)) {
            return Mono.error(new BusinessException("Informe uma página válida e entre 1 e 50 resultados por página."));
        }

        return Mono.fromCallable(() -> PageResponse.from(
                        repository.findPageByPesquisa(termo, PageRequest.of(page, size))
                                .map(cliente -> mapper.map(cliente, ClienteResponse.class))))
                .subscribeOn(Schedulers.boundedElastic())
                .onErrorResume(DataAccessException.class, error -> Mono.fromCallable(
                                () -> toPage(buscarClientesNoSnapshot(termo, error), page, size)
                        )
                        .subscribeOn(Schedulers.boundedElastic()));
    }

    @Override
    public Mono<PageResponse<ClienteResponse>> buscarPorDocumento(String documento, int page, int size) {
        String documentoNormalizado = documento.replaceAll("\\D", "");
        if (documentoNormalizado.length() != 11 && documentoNormalizado.length() != 14) {
            return Mono.error(new BusinessException("Informe um CPF ou CNPJ válido."));
        }
        if (!isValidPage(page, size)) {
            return Mono.error(new BusinessException("Informe uma página válida e entre 1 e 50 resultados por página."));
        }

        return Mono.fromCallable(() -> PageResponse.from(
                        repository.findByDocumento(documentoNormalizado, PageRequest.of(page, size))
                                .map(cliente -> mapper.map(cliente, ClienteResponse.class))))
                .subscribeOn(Schedulers.boundedElastic())
                .onErrorResume(DataAccessException.class, error -> Mono.fromCallable(() ->
                        toPage(buscarPorDocumentoNoSnapshot(documentoNormalizado, error), page, size)
                ).subscribeOn(Schedulers.boundedElastic()));
    }

    private List<ClienteResponse> buscarClientesNoSnapshot(String pesquisa, DataAccessException databaseError) {
        CatalogSnapshot snapshot = catalogSnapshotService.getSnapshot().orElseThrow(() -> databaseError);
        log.warn("Consulta de clientes indisponível no SQL; usando o snapshot de {}.", snapshot.carregadoEm());
        String term = normalize(pesquisa);
        return snapshot.clientes().stream()
                .filter(cliente ->
                        equalsIgnoreCase(cliente.getCodigo(), pesquisa)
                                || equalsIgnoreCase(cliente.getCgc(), pesquisa)
                                || contains(cliente.getNome(), term)
                                || endsWith(cliente.getTelefone(), term)
                                || startsWith(cliente.getEmail(), term)
                )
                .sorted(customerNameOrder())
                .toList();
    }

    private List<ClienteResponse> buscarPorDocumentoNoSnapshot(String documento, DataAccessException databaseError) {
        CatalogSnapshot snapshot = catalogSnapshotService.getSnapshot().orElseThrow(() -> databaseError);
        log.warn("Consulta de documento indisponível no SQL; usando o snapshot de {}.", snapshot.carregadoEm());
        return snapshot.clientes().stream()
                .filter(cliente -> digitsOnly(cliente.getCgc()).equals(documento))
                .sorted(customerNameOrder())
                .toList();
    }

    private PageResponse<ClienteResponse> toPage(List<ClienteResponse> matches, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        int start = (int) Math.min((long) page * size, matches.size());
        int end = Math.min(start + size, matches.size());
        return PageResponse.from(new PageImpl<>(matches.subList(start, end), pageable, matches.size()));
    }

    private static Comparator<ClienteResponse> customerNameOrder() {
        return Comparator.comparing(
                cliente -> cliente.getNome() == null ? "" : cliente.getNome(),
                String.CASE_INSENSITIVE_ORDER
        );
    }

    private static String normalize(String value) {
        return value == null ? "" : value.toLowerCase(Locale.ROOT);
    }

    private static boolean equalsIgnoreCase(String value, String term) {
        return value != null && value.equalsIgnoreCase(term);
    }

    private static boolean contains(String value, String term) {
        return value != null && normalize(value).contains(term);
    }

    private static boolean endsWith(String value, String term) {
        return value != null && normalize(value).endsWith(term);
    }

    private static boolean startsWith(String value, String term) {
        return value != null && normalize(value).startsWith(term);
    }

    private static String digitsOnly(String value) {
        return value == null ? "" : value.trim().replace(".", "").replace("-", "").replace("/", "");
    }

    private boolean isValidPage(int page, int size) {
        return page >= 0 && size >= 1 && size <= MAX_PAGE_SIZE;
    }
}
