package com.jfcbxp.supervendedor.service.impl;

import com.jfcbxp.supervendedor.domain.Cliente;
import com.jfcbxp.supervendedor.dto.response.ClienteResponse;
import com.jfcbxp.supervendedor.exeption.BusinessException;
import com.jfcbxp.supervendedor.repository.ClienteRepository;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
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

    @Test
    void searchesByNormalizedCpfOrCnpj() {
        PageRequest pageRequest = PageRequest.of(0, 10);
        when(repository.findByDocumento("12345678901", pageRequest))
                .thenReturn(new PageImpl<>(List.of(cliente), pageRequest, 1));
        when(mapper.map(cliente, ClienteResponse.class)).thenReturn(response);

        StepVerifier.create(service.buscarPorDocumento("123.456.789-01", 0, 10))
                .assertNext(page -> {
                    org.junit.jupiter.api.Assertions.assertEquals(List.of(response), page.content());
                    org.junit.jupiter.api.Assertions.assertEquals(1, page.totalElements());
                    org.junit.jupiter.api.Assertions.assertEquals(1, page.totalPages());
                    org.junit.jupiter.api.Assertions.assertFalse(page.hasNext());
                })
                .verifyComplete();

        verify(repository).findByDocumento("12345678901", pageRequest);
    }

    @Test
    void rejectsInvalidDocumentLength() {
        StepVerifier.create(service.buscarPorDocumento("123456", 0, 10))
                .expectError(BusinessException.class)
                .verify();

        verify(repository, never()).findByDocumento(
                org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.any()
        );
    }

    @Test
    void searchesCustomersByNameWithRequestedPage() {
        PageRequest pageRequest = PageRequest.of(1, 10);
        when(repository.findPageByPesquisa("Ana", pageRequest))
                .thenReturn(new PageImpl<>(List.of(cliente), pageRequest, 11));
        when(mapper.map(cliente, ClienteResponse.class)).thenReturn(response);

        StepVerifier.create(service.buscarClientePaginado("Ana", 1, 10))
                .assertNext(page -> {
                    org.junit.jupiter.api.Assertions.assertEquals(1, page.page());
                    org.junit.jupiter.api.Assertions.assertEquals(10, page.size());
                    org.junit.jupiter.api.Assertions.assertEquals(11, page.totalElements());
                    org.junit.jupiter.api.Assertions.assertEquals(2, page.totalPages());
                    org.junit.jupiter.api.Assertions.assertFalse(page.hasNext());
                    org.junit.jupiter.api.Assertions.assertTrue(page.hasPrevious());
                })
                .verifyComplete();

        verify(repository).findPageByPesquisa("Ana", pageRequest);
    }

    @Test
    void rejectsPageSizesAboveServerLimit() {
        StepVerifier.create(service.buscarClientePaginado("Ana", 0, 51))
                .expectError(BusinessException.class)
                .verify();

        verify(repository, never()).findPageByPesquisa(
                org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.any()
        );
    }
}
