package com.jfcbxp.supervendedor.service.impl;

import com.jfcbxp.supervendedor.client.OrcamentoClient;
import com.jfcbxp.supervendedor.domain.Cliente;
import com.jfcbxp.supervendedor.domain.Meta;
import com.jfcbxp.supervendedor.dto.request.OrcamentoItemRequest;
import com.jfcbxp.supervendedor.dto.request.OrcamentoRequest;
import com.jfcbxp.supervendedor.dto.request.ProtheusOrcamentoRequest;
import com.jfcbxp.supervendedor.dto.response.OrcamentoResponse;
import com.jfcbxp.supervendedor.exeption.BusinessException;
import com.jfcbxp.supervendedor.repository.ClienteRepository;
import com.jfcbxp.supervendedor.repository.MetaRepository;
import com.jfcbxp.supervendedor.repository.ProdutoProjection;
import com.jfcbxp.supervendedor.repository.ProdutoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OrcamentoServiceImplTest {
    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private MetaRepository metaRepository;

    @Mock
    private ProdutoRepository produtoRepository;

    @Mock
    private OrcamentoClient client;

    private OrcamentoServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new OrcamentoServiceImpl(clienteRepository, metaRepository, produtoRepository, client);
    }

    @Test
    void derivesSellerAndCompanyFromAuthenticatedDataBeforeCreatingQuote() {
        OrcamentoRequest request = request("P001");
        when(clienteRepository.findFirstByCodigoAndLoja("C001", "01")).thenReturn(new Cliente());
        when(produtoRepository.buscarPorCodigos(any())).thenReturn(List.of(product("P001")));
        when(metaRepository.findByCodigoVendedorAndData("V001", LocalDate.now(), LocalDate.now()))
                .thenReturn(meta("01"));
        when(client.criar(any(ProtheusOrcamentoRequest.class)))
                .thenReturn(Mono.just(OrcamentoResponse.builder().sucesso(true).numero("000123").build()));

        StepVerifier.create(service.criar("V001", request))
                .assertNext(response -> assertEquals("000123", response.getNumero()))
                .verifyComplete();

        ArgumentCaptor<ProtheusOrcamentoRequest> captor = ArgumentCaptor.forClass(ProtheusOrcamentoRequest.class);
        verify(client).criar(captor.capture());
        assertEquals("V001", captor.getValue().getCodigoVendedor());
        assertEquals("01", captor.getValue().getEmpresa());
        assertEquals("P001", captor.getValue().getItens().get(0).getCodigoProduto());
    }

    @Test
    void rejectsUnknownCustomerWithoutCallingProtheus() {
        when(clienteRepository.findFirstByCodigoAndLoja("C001", "01")).thenReturn(null);

        StepVerifier.create(service.criar("V001", request("P001")))
                .expectError(BusinessException.class)
                .verify();

        verify(client, never()).criar(any(ProtheusOrcamentoRequest.class));
    }

    @Test
    void createsQuoteWithoutCustomerAndLeavesDefaultResolutionToProtheus() {
        when(produtoRepository.buscarPorCodigos(any())).thenReturn(List.of(product("P001")));
        when(metaRepository.findByCodigoVendedorAndData("V001", LocalDate.now(), LocalDate.now()))
                .thenReturn(meta("01"));
        when(client.criar(any(ProtheusOrcamentoRequest.class)))
                .thenReturn(Mono.just(OrcamentoResponse.builder().sucesso(true).numero("000123").build()));

        StepVerifier.create(service.criar("V001", requestWithoutCustomer("P001")))
                .assertNext(response -> assertEquals("000123", response.getNumero()))
                .verifyComplete();

        ArgumentCaptor<ProtheusOrcamentoRequest> captor = ArgumentCaptor.forClass(ProtheusOrcamentoRequest.class);
        verify(client).criar(captor.capture());
        assertNull(captor.getValue().getCodigoCliente());
        assertNull(captor.getValue().getLojaCliente());
        verify(clienteRepository, never()).findFirstByCodigoAndLoja(any(), any());
    }

    @Test
    void rejectsPartiallySpecifiedCustomerWithoutCallingProtheus() {
        OrcamentoRequest request = request("P001");
        request.setLojaCliente(null);

        StepVerifier.create(service.criar("V001", request))
                .expectError(BusinessException.class)
                .verify();

        verify(clienteRepository, never()).findFirstByCodigoAndLoja(any(), any());
        verify(client, never()).criar(any(ProtheusOrcamentoRequest.class));
    }

    @Test
    void rejectsDuplicateProductsBeforeCallingProtheus() {
        OrcamentoRequest request = request("P001", "P001");
        when(clienteRepository.findFirstByCodigoAndLoja("C001", "01")).thenReturn(new Cliente());

        StepVerifier.create(service.criar("V001", request))
                .expectError(BusinessException.class)
                .verify();

        verify(client, never()).criar(any(ProtheusOrcamentoRequest.class));
        verify(produtoRepository, never()).buscarPorCodigos(any());
    }

    private OrcamentoRequest request(String... productCodes) {
        return requestBuilder(productCodes)
                .codigoCliente("C001")
                .lojaCliente("01")
                .build();
    }

    private OrcamentoRequest requestWithoutCustomer(String... productCodes) {
        return requestBuilder(productCodes).build();
    }

    private OrcamentoRequest.OrcamentoRequestBuilder requestBuilder(String... productCodes) {
        return OrcamentoRequest.builder()
                .itens(java.util.Arrays.stream(productCodes)
                        .map(code -> OrcamentoItemRequest.builder()
                                .codigoProduto(code)
                                .quantidade(BigDecimal.ONE)
                                .build())
                        .toList());
    }

    private Meta meta(String empresa) {
        Meta meta = new Meta();
        meta.setEmpresa(empresa);
        return meta;
    }

    private ProdutoProjection product(String codigo) {
        return new ProdutoProjection() {
            @Override
            public String getCodigo() {
                return codigo;
            }

            @Override
            public String getDescricao() {
                return "Produto";
            }

            @Override
            public String getUnidade() {
                return "UN";
            }

            @Override
            public BigDecimal getPreco() {
                return new BigDecimal("12.50");
            }
        };
    }
}
