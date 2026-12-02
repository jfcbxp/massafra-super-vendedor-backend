package com.jfcbxp.supervendedor.resource.impl;

import com.jfcbxp.supervendedor.dto.response.ClienteResponse;
import com.jfcbxp.supervendedor.dto.response.PageResponse;
import com.jfcbxp.supervendedor.resource.ClienteResource;
import com.jfcbxp.supervendedor.service.ClienteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/cliente")
public class ClienteResourceImpl implements ClienteResource {
    private final ClienteService service;

    @Override
    public ResponseEntity<Flux<ClienteResponse>> buscarCliente(@PathVariable String pesquisa) {
        return ResponseEntity.ok(service.buscarCliente(pesquisa)) ;
    }

    @Override
    public ResponseEntity<Mono<PageResponse<ClienteResponse>>> buscarClientePaginado(
            @PathVariable String pesquisa,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(service.buscarClientePaginado(pesquisa, page, size));
    }

    @Override
    public ResponseEntity<Mono<PageResponse<ClienteResponse>>> buscarPorDocumento(
            @PathVariable String documento,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(service.buscarPorDocumento(documento, page, size));
    }
}
