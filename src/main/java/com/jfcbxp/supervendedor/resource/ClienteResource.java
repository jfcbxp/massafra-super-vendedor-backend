package com.jfcbxp.supervendedor.resource;

import com.jfcbxp.supervendedor.dto.response.ClienteResponse;
import com.jfcbxp.supervendedor.dto.response.PageResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ClienteResource {

    @GetMapping(value = "/{pesquisa}")
    ResponseEntity<Flux<ClienteResponse>> buscarCliente(@PathVariable String pesquisa);

    @GetMapping(value = "/pesquisa/{pesquisa}")
    ResponseEntity<Mono<PageResponse<ClienteResponse>>> buscarClientePaginado(
            @PathVariable String pesquisa,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    );

    @GetMapping(value = "/documento/{documento}")
    ResponseEntity<Mono<PageResponse<ClienteResponse>>> buscarPorDocumento(
            @PathVariable String documento,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    );

}
