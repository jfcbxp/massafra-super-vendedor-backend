package com.jfcbxp.supervendedor.resource.impl;

import com.jfcbxp.supervendedor.dto.response.ProdutoResponse;
import com.jfcbxp.supervendedor.dto.response.PageResponse;
import com.jfcbxp.supervendedor.resource.ProdutoResource;
import com.jfcbxp.supervendedor.service.ProdutoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("/produto")
public class ProdutoResourceImpl implements ProdutoResource {
    private final ProdutoService service;

    @Override
    public ResponseEntity<Mono<PageResponse<ProdutoResponse>>> buscarPorPesquisa(
            @PathVariable String pesquisa,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(service.buscarPorPesquisa(pesquisa, page, size));
    }
}
