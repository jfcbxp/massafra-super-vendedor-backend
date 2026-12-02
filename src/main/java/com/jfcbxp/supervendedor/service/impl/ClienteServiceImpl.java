package com.jfcbxp.supervendedor.service.impl;

import com.jfcbxp.supervendedor.dto.response.ClienteResponse;
import com.jfcbxp.supervendedor.dto.response.PageResponse;
import com.jfcbxp.supervendedor.exeption.BusinessException;
import com.jfcbxp.supervendedor.repository.ClienteRepository;
import com.jfcbxp.supervendedor.service.ClienteService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

@Service
@RequiredArgsConstructor
public class ClienteServiceImpl implements ClienteService {

    private static final int MAX_PAGE_SIZE = 50;

    private final ClienteRepository repository;
    private final ModelMapper mapper;

    @Override
    public Flux<ClienteResponse> buscarCliente(String pesquisa) {
        return Mono.fromCallable(() -> repository.findByPesquisa(pesquisa))
                .subscribeOn(Schedulers.boundedElastic())
                .flatMapMany(Flux::fromIterable)
                .map(cliente -> mapper.map(cliente, ClienteResponse.class));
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
                .subscribeOn(Schedulers.boundedElastic());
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
                .subscribeOn(Schedulers.boundedElastic());
    }

    private boolean isValidPage(int page, int size) {
        return page >= 0 && size >= 1 && size <= MAX_PAGE_SIZE;
    }
}
