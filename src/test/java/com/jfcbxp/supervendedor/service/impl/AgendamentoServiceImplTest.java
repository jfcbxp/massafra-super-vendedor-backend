package com.jfcbxp.supervendedor.service.impl;

import com.jfcbxp.supervendedor.client.AgendamentoClient;
import com.jfcbxp.supervendedor.dto.request.AgendamentoRequest;
import com.jfcbxp.supervendedor.repository.AgendamentoRepository;
import com.jfcbxp.supervendedor.repository.TotalizadorAgendamentoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.modelmapper.ModelMapper;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.redisson.api.RMapReactive;
import org.redisson.api.RedissonReactiveClient;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AgendamentoServiceImplTest {

    @Mock
    private AgendamentoRepository repository;

    @Mock
    private TotalizadorAgendamentoRepository totalizadorRepository;

    @Mock
    private RedissonReactiveClient redissonReactiveClient;

    @Mock
    private ModelMapper mapper;

    @Mock
    private AgendamentoClient client;

    @Mock
    private RMapReactive<Object, Object> cache;

    @InjectMocks
    private AgendamentoServiceImpl service;

    private AgendamentoRequest request;

    @BeforeEach
    void setUp() {
        request = AgendamentoRequest.builder()
                .codigoVendedor("seller-1")
                .build();
    }

    @Test
    void clearsAllSellerCachesAfterCreatingAppointment() {
        when(client.cadastrar(request)).thenReturn(Mono.empty());
        when(redissonReactiveClient.getMap(anyString())).thenReturn(cache);
        when(cache.delete()).thenReturn(Mono.just(true));

        StepVerifier.create(service.cadastrar(request))
                .verifyComplete();

        verify(client).cadastrar(request);
        verify(redissonReactiveClient).getMap("agendamento:seller-1");
        verify(redissonReactiveClient).getMap("agendamento:totalizador:diario:seller-1");
        verify(redissonReactiveClient).getMap("agendamento:totalizador:mensal:seller-1");
        verify(cache, org.mockito.Mockito.times(3)).delete();
    }

    @Test
    void leavesCachesUntouchedWhenCreatingAppointmentFails() {
        RuntimeException failure = new RuntimeException("Protheus unavailable");
        when(client.cadastrar(request)).thenReturn(Mono.error(failure));

        StepVerifier.create(service.cadastrar(request))
                .expectErrorMatches(error -> error == failure)
                .verify();

        verify(redissonReactiveClient, never()).getMap(anyString());
    }
}
