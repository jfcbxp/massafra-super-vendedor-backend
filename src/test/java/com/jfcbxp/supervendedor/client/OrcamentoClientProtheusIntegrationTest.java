package com.jfcbxp.supervendedor.client;

import com.jfcbxp.supervendedor.config.ForexClientConfig;
import com.jfcbxp.supervendedor.dto.request.ProtheusOrcamentoRequest;
import com.jfcbxp.supervendedor.dto.response.OrcamentoResponse;
import feign.FeignException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.web.reactive.function.client.WebClient;
import reactivefeign.spring.config.EnableReactiveFeignClients;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@EnabledIfEnvironmentVariable(named = "RUN_PROTHEUS_INTEGRATION_TESTS", matches = "true")
@SpringBootTest(
        classes = OrcamentoClientProtheusIntegrationTest.TestApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.NONE
)
class OrcamentoClientProtheusIntegrationTest {
    @Autowired
    private OrcamentoClient client;

    @Autowired
    private AtomicReference<List<String>> outgoingAuthorization;

    @Test
    void authenticatesAndReachesAdvplValidationWithoutCreatingAQuote() {
        ProtheusOrcamentoRequest request = ProtheusOrcamentoRequest.builder()
                .empresa("01")
                .codigoVendedor("000053")
                .codigoCliente("TESTE")
                .lojaCliente("01")
                .itens(List.of())
                .build();

        OrcamentoResponse response = null;
        RuntimeException requestFailure = null;
        try {
            response = client.criar(request).block(Duration.ofSeconds(30));
        } catch (RuntimeException exception) {
            requestFailure = exception;
        }

        String credentials = System.getenv("BASE_PROTHEUS_USER") + ":"
                + System.getenv("BASE_PROTHEUS_PASS");
        String expectedAuthorization = "Basic " + Base64.getEncoder()
                .encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
        List<String> actualAuthorization = outgoingAuthorization.get();
        assertNotNull(actualAuthorization, "The outgoing request header probe did not run.");
        assertEquals(1, actualAuthorization.size(), "The request must have exactly one Authorization value.");
        assertTrue(actualAuthorization.get(0).startsWith("Basic "), "The Authorization scheme must be Basic.");
        assertTrue(expectedAuthorization.equals(actualAuthorization.get(0)), "The Basic credentials do not match the configured environment.");
        if (requestFailure != null) {
            FeignException feignException = findFeignException(requestFailure);
            assertNotNull(feignException, "The Protheus request failed with an unexpected error.");
            assertEquals(422, feignException.status(), "The request must reach ADVPL validation, not fail authentication.");
            assertTrue(
                    feignException.getMessage().contains("Informe entre 1 e 50 produtos."),
                    "The Protheus response must be the expected no-items validation."
            );
            return;
        }

        assertNotNull(response);
        assertFalse(response.isSucesso());
        assertEquals("Informe entre 1 e 50 produtos.", response.getMensagem());
        assertNull(response.getNumero());
    }

    private static FeignException findFeignException(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof FeignException feignException) {
                return feignException;
            }
        }
        return null;
    }

    @SpringBootConfiguration
    @EnableAutoConfiguration(excludeName = {
            "org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration",
            "org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration",
            "org.springframework.boot.data.redis.autoconfigure.DataRedisAutoConfiguration",
            "org.redisson.spring.starter.RedissonAutoConfigurationV4"
    })
    @EnableReactiveFeignClients(clients = OrcamentoClient.class)
    @Import(ForexClientConfig.class)
    static class TestApplication {
        @Bean
        AtomicReference<List<String>> outgoingAuthorization() {
            return new AtomicReference<>();
        }

        @Bean
        WebClient.Builder webClientBuilder(AtomicReference<List<String>> outgoingAuthorization) {
            return WebClient.builder().filter((request, next) -> {
                outgoingAuthorization.set(List.copyOf(request.headers().getOrEmpty("Authorization")));
                return next.exchange(request);
            });
        }
    }
}
