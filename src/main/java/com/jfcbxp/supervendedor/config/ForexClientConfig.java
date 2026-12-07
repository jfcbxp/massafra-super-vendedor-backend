package com.jfcbxp.supervendedor.config;

import feign.RetryableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactivefeign.ReactiveOptions;
import reactivefeign.client.ReactiveHttpRequestInterceptor;
import reactivefeign.client.ReactiveHttpRequestInterceptors;
import reactivefeign.client.statushandler.ReactiveStatusHandler;
import reactivefeign.client.statushandler.ReactiveStatusHandlers;
import reactivefeign.retry.BasicReactiveRetryPolicy;
import reactivefeign.retry.ReactiveRetryPolicy;
import reactivefeign.webclient.WebReactiveOptions;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.Locale;

@Configuration
public class ForexClientConfig {
    private static final String API_KEY_HEADER = "X-API-KEY";
    private final String user;
    private final String pass;

    public ForexClientConfig(
            @Value("${protheus.user}")
            String user,
            @Value("${protheus.pass}")
            String pass
    ) {
        this.user = user;
        this.pass = pass;
    }

    @Bean
    public ReactiveOptions reactiveOptions() {
        return new WebReactiveOptions.Builder()
                .setReadTimeoutMillis(120000)
                .setWriteTimeoutMillis(120000)
                .setResponseTimeoutMillis(120000)
                .build();
    }

    @Bean
    @ConditionalOnProperty(name = "BASE_PROTHEUS_API_KEY")
    public ReactiveHttpRequestInterceptor apiKeyInterceptor(
            @Value("${BASE_PROTHEUS_API_KEY}") String apiKey
    ) {
        return ReactiveHttpRequestInterceptors.addHeader(API_KEY_HEADER, apiKey);
    }

    @Bean
    public ReactiveHttpRequestInterceptor basicAuthInterceptor() {
        String authHeader = "Basic " + Base64.getEncoder()
                .encodeToString((user + ":" + pass).getBytes(StandardCharsets.UTF_8));
        return ReactiveHttpRequestInterceptors.addHeader("Authorization", authHeader);
    }


    @Bean
    public ReactiveStatusHandler reactiveStatusHandler() {
        return ReactiveStatusHandlers.throwOnStatus(
                (status) -> (status == 500),
                (methodKey, response) -> {
                    // A failure response can follow a committed quote, so quote creation must not retry automatically.
                    if (methodKey.toLowerCase(Locale.ROOT).contains("orcamento")) {
                        return new IllegalStateException("Protheus returned HTTP 500 while creating a quote.");
                    }
                    return new RetryableException(response.status(), "", null, Date.from(Instant.EPOCH), null);
                });
    }

    @Bean
    public ReactiveRetryPolicy reactiveRetryPolicy() {
        return BasicReactiveRetryPolicy.retryWithBackoff(3, 2000);
    }

}
