package com.jfcbxp.supervendedor.resource;

import com.jfcbxp.supervendedor.dto.response.ProdutoResponse;
import com.jfcbxp.supervendedor.dto.response.PageResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import reactor.core.publisher.Mono;

public interface ProdutoResource {
    @GetMapping(value = "/{pesquisa}")
    ResponseEntity<Mono<PageResponse<ProdutoResponse>>> buscarPorPesquisa(
            @PathVariable String pesquisa,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    );
}
