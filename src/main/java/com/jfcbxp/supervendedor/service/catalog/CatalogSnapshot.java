package com.jfcbxp.supervendedor.service.catalog;

import com.jfcbxp.supervendedor.dto.response.ClienteResponse;
import com.jfcbxp.supervendedor.dto.response.ProdutoResponse;

import java.time.Instant;
import java.util.List;

public record CatalogSnapshot(
        List<CachedProduct> produtos,
        List<ClienteResponse> clientes,
        Instant carregadoEm
) {
    public record CachedProduct(
            ProdutoResponse produto,
            String pesquisa,
            boolean disponivelOrcamento
    ) {
    }
}
