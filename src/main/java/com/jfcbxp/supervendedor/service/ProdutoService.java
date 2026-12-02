package com.jfcbxp.supervendedor.service;

import com.jfcbxp.supervendedor.dto.response.ProdutoResponse;
import com.jfcbxp.supervendedor.dto.response.PageResponse;
import reactor.core.publisher.Mono;

public interface ProdutoService {
    Mono<PageResponse<ProdutoResponse>> buscarPorPesquisa(String pesquisa, int page, int size);
}
