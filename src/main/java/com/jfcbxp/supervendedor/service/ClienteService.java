package com.jfcbxp.supervendedor.service;

import com.jfcbxp.supervendedor.dto.response.ClienteResponse;
import com.jfcbxp.supervendedor.dto.response.PageResponse;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ClienteService {
    Flux<ClienteResponse> buscarCliente(String pesquisa);
    Mono<PageResponse<ClienteResponse>> buscarClientePaginado(String pesquisa, int page, int size);
    Mono<PageResponse<ClienteResponse>> buscarPorDocumento(String documento, int page, int size);
}
