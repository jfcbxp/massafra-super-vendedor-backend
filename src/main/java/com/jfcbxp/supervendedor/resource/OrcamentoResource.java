package com.jfcbxp.supervendedor.resource;

import com.jfcbxp.supervendedor.dto.request.OrcamentoRequest;
import com.jfcbxp.supervendedor.dto.response.OrcamentoResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import reactor.core.publisher.Mono;

public interface OrcamentoResource {
    @PostMapping
    ResponseEntity<Mono<OrcamentoResponse>> criar(
            @AuthenticationPrincipal String codigoVendedor,
            @Valid @RequestBody OrcamentoRequest request);
}
