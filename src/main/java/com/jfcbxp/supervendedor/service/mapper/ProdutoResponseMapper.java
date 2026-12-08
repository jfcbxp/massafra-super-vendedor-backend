package com.jfcbxp.supervendedor.service.mapper;

import com.jfcbxp.supervendedor.dto.response.EstoqueProdutoResponse;
import com.jfcbxp.supervendedor.dto.response.ProdutoResponse;
import com.jfcbxp.supervendedor.repository.ProdutoBuscaProjection;
import com.jfcbxp.supervendedor.repository.ProdutoEstoqueProjection;

import java.util.List;

public final class ProdutoResponseMapper {
    private ProdutoResponseMapper() {
    }

    public static ProdutoResponse toResponse(
            ProdutoBuscaProjection produto,
            List<EstoqueProdutoResponse> estoques
    ) {
        return ProdutoResponse.builder()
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
                .estoques(estoques)
                .build();
    }

    public static EstoqueProdutoResponse toResponse(ProdutoEstoqueProjection estoque) {
        return new EstoqueProdutoResponse(
                trimOrEmpty(estoque.getEmpresa()),
                trimOrEmpty(estoque.getArmazem()),
                estoque.getFisico(),
                estoque.getReservado(),
                estoque.getDisponivel()
        );
    }

    public static String trimOrEmpty(String value) {
        return value == null ? "" : value.trim();
    }
}
