package com.jfcbxp.supervendedor.service.impl;

import com.jfcbxp.supervendedor.dto.response.ProdutoResponse;
import com.jfcbxp.supervendedor.dto.response.EstoqueProdutoResponse;
import com.jfcbxp.supervendedor.dto.response.PageResponse;
import com.jfcbxp.supervendedor.exeption.BusinessException;
import com.jfcbxp.supervendedor.repository.ProdutoRepository;
import com.jfcbxp.supervendedor.service.catalog.CatalogSnapshot;
import com.jfcbxp.supervendedor.service.catalog.CatalogSnapshotService;
import com.jfcbxp.supervendedor.service.ProdutoService;
import com.jfcbxp.supervendedor.service.mapper.ProdutoResponseMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProdutoServiceImpl implements ProdutoService {
    private static final int MAX_PAGE_SIZE = 50;

    private final ProdutoRepository repository;
    private final CatalogSnapshotService catalogSnapshotService;

    @Override
    public Mono<PageResponse<ProdutoResponse>> buscarPorPesquisa(String pesquisa, int page, int size) {
        String termo = pesquisa.trim();
        if (termo.length() < 2) {
            return Mono.error(new BusinessException("Informe ao menos dois caracteres para pesquisar produtos."));
        }
        if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
            return Mono.error(new BusinessException("Informe uma página válida e entre 1 e 50 resultados por página."));
        }

        Pageable pageable = PageRequest.of(page, size);
        return Mono.fromCallable(() -> {
                    var produtos = repository.buscarPorPesquisa(termo, pageable);
                    List<String> codigos = produtos.getContent().stream()
                            .map(produto -> trimOrEmpty(produto.getCodigo()))
                            .toList();
                    Map<String, List<EstoqueProdutoResponse>> estoques = codigos.isEmpty()
                            ? Map.of()
                            : repository.buscarEstoquesPorCodigos(codigos).stream()
                                    .collect(Collectors.groupingBy(
                                            estoque -> trimOrEmpty(estoque.getCodigo()),
                                            Collectors.mapping(
                                                    estoque -> new EstoqueProdutoResponse(
                                                            trimOrEmpty(estoque.getEmpresa()),
                                                            trimOrEmpty(estoque.getArmazem()),
                                                            estoque.getFisico(),
                                                            estoque.getReservado(),
                                                            estoque.getDisponivel()
                                                    ),
                                                    Collectors.toList()
                                            )
                                    ));

                    return PageResponse.from(produtos.map(produto -> ProdutoResponseMapper.toResponse(
                            produto,
                            estoques.getOrDefault(trimOrEmpty(produto.getCodigo()), List.of())
                    )));
                })
                .subscribeOn(Schedulers.boundedElastic())
                .onErrorResume(DataAccessException.class, error -> Mono.fromCallable(
                                () -> buscarNoSnapshot(termo, page, size, error)
                        )
                        .subscribeOn(Schedulers.boundedElastic()));
    }

    private PageResponse<ProdutoResponse> buscarNoSnapshot(
            String termo,
            int page,
            int size,
            DataAccessException databaseError
    ) {
        CatalogSnapshot snapshot = catalogSnapshotService.getSnapshot().orElseThrow(() -> databaseError);
        log.warn("Consulta de produtos indisponível no SQL; usando o snapshot de {}.", snapshot.carregadoEm());

        String normalizedTerm = termo.toLowerCase(Locale.ROOT);
        List<ProdutoResponse> matches = snapshot.produtos().stream()
                .filter(product -> product.pesquisa().contains(normalizedTerm))
                .map(CatalogSnapshot.CachedProduct::produto)
                .toList();
        Pageable pageable = PageRequest.of(page, size);
        int start = (int) Math.min((long) page * size, matches.size());
        int end = Math.min(start + size, matches.size());
        return PageResponse.from(new PageImpl<>(matches.subList(start, end), pageable, matches.size()));
    }

    private static String trimOrEmpty(String value) {
        return ProdutoResponseMapper.trimOrEmpty(value);
    }
}
