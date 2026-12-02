package com.jfcbxp.supervendedor.service;

import com.jfcbxp.supervendedor.dto.request.OrcamentoRequest;
import com.jfcbxp.supervendedor.dto.response.OrcamentoResponse;
import reactor.core.publisher.Mono;

public interface OrcamentoService {
    Mono<OrcamentoResponse> criar(String codigoVendedor, OrcamentoRequest request);
}
