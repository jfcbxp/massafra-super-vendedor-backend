package com.jfcbxp.supervendedor.service.impl;

import com.jfcbxp.supervendedor.dto.response.ProdutoResponse;
import com.jfcbxp.supervendedor.dto.response.EstoqueProdutoResponse;
import com.jfcbxp.supervendedor.dto.response.PageResponse;
import com.jfcbxp.supervendedor.exeption.BusinessException;
import com.jfcbxp.supervendedor.repository.ProdutoRepository;
import com.jfcbxp.supervendedor.service.ProdutoService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProdutoServiceImpl implements ProdutoService {
    private static final int MAX_PAGE_SIZE = 50;

    private final ProdutoRepository repository;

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

                    return PageResponse.from(produtos.map(produto -> ProdutoResponse.builder()
                            .codigo(trimOrEmpty(produto.getCodigo()))
                            .descricao(trimOrEmpty(produto.getDescricao()))
                            .unidade(trimOrEmpty(produto.getUnidade()))
                            .preco(produto.getPreco())
                            .codigoBarras(trimOrEmpty(produto.getCodigoBarras()))
                            .fatorVenda(produto.getFatorVenda())
                            .referencia(trimOrEmpty(produto.getReferencia()))
                            .marca(trimOrEmpty(produto.getMarca()))
                            .curva(trimOrEmpty(produto.getCurva()))
                            .precoSaldao(produto.getPrecoSaldao())
                            .precoAvista(produto.getPrecoAvista())
                            .precoPromocional(produto.getPrecoPromocional())
                            .estoqueLoja(produto.getEstoqueLoja())
                            .estoqueGalpao(produto.getEstoqueGalpao())
                            .estoqueCMassafra(produto.getEstoqueCMassafra())
                            .estoques(estoques.getOrDefault(trimOrEmpty(produto.getCodigo()), List.of()))
                            .build()));
                })
                .subscribeOn(Schedulers.boundedElastic());
    }

    private static String trimOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
