package com.jfcbxp.supervendedor.resource.impl;

import com.jfcbxp.supervendedor.dto.request.OrcamentoRequest;
import com.jfcbxp.supervendedor.dto.response.OrcamentoResponse;
import com.jfcbxp.supervendedor.resource.OrcamentoResource;
import com.jfcbxp.supervendedor.service.OrcamentoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping("/orcamento")
public class OrcamentoResourceImpl implements OrcamentoResource {
    private final OrcamentoService service;

    @Override
    public ResponseEntity<Mono<OrcamentoResponse>> criar(String codigoVendedor, OrcamentoRequest request) {
        return ResponseEntity.ok(service.criar(codigoVendedor, request));
    }
}
