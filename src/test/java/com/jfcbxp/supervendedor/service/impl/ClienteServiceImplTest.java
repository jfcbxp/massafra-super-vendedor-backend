package com.jfcbxp.supervendedor.service.impl;

import com.jfcbxp.supervendedor.domain.Cliente;
import com.jfcbxp.supervendedor.dto.response.ClienteResponse;
import com.jfcbxp.supervendedor.repository.ClienteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.modelmapper.ModelMapper;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.test.StepVerifier;

import java.util.List;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ClienteServiceImplTest {

    @Mock
    private ClienteRepository repository;

    @Mock
    private ModelMapper mapper;

    @InjectMocks
    private ClienteServiceImpl service;

    private Cliente cliente;
    private ClienteResponse response;

    @BeforeEach
    void setUp() {
        cliente = new Cliente();
        cliente.setId(7);
        cliente.setNome("Ana Silva");

        response = ClienteResponse.builder()
                .id(7)
                .nome("Ana Silva")
                .build();
    }

    @Test
    void mapsRepositoryResultsToResponses() {
        when(repository.findByPesquisa("Ana")).thenReturn(List.of(cliente));
        when(mapper.map(cliente, ClienteResponse.class)).thenReturn(response);

        Flux<ClienteResponse> result = service.buscarCliente("Ana");

        StepVerifier.create(result)
                .expectNext(response)
                .verifyComplete();

        verify(repository).findByPesquisa("Ana");
        verify(mapper).map(cliente, ClienteResponse.class);
    }

    @Test
    void completesWithoutMappingWhenNoClientsMatch() {
        when(repository.findByPesquisa("missing")).thenReturn(List.of());

        StepVerifier.create(service.buscarCliente("missing"))
                .verifyComplete();

        verify(mapper, never()).map(cliente, ClienteResponse.class);
    }
}
