package com.jfcbxp.supervendedor.client;

import com.jfcbxp.supervendedor.config.ForexClientConfig;
import com.jfcbxp.supervendedor.dto.request.ProtheusOrcamentoRequest;
import com.jfcbxp.supervendedor.dto.response.OrcamentoResponse;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import reactivefeign.spring.config.ReactiveFeignClient;
import reactor.core.publisher.Mono;

@ReactiveFeignClient(name = "orcamento-client", url = "${protheus.url}", configuration = ForexClientConfig.class)
public interface OrcamentoClient {
    @PostMapping(value = "/apiorc/v1/orcamento", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    Mono<OrcamentoResponse> criar(@RequestBody ProtheusOrcamentoRequest request);
}
