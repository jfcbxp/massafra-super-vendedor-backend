package com.jfcbxp.supervendedor.service.impl;

import com.jfcbxp.supervendedor.client.OrcamentoClient;
import com.jfcbxp.supervendedor.domain.Cliente;
import com.jfcbxp.supervendedor.dto.request.OrcamentoItemRequest;
import com.jfcbxp.supervendedor.dto.request.OrcamentoRequest;
import com.jfcbxp.supervendedor.dto.request.ProtheusOrcamentoRequest;
import com.jfcbxp.supervendedor.dto.response.OrcamentoResponse;
import com.jfcbxp.supervendedor.exeption.BusinessException;
import com.jfcbxp.supervendedor.repository.ClienteRepository;
import com.jfcbxp.supervendedor.repository.ProdutoProjection;
import com.jfcbxp.supervendedor.repository.ProdutoRepository;
import com.jfcbxp.supervendedor.service.catalog.CatalogSnapshot;
import com.jfcbxp.supervendedor.service.catalog.CatalogSnapshotService;
import com.jfcbxp.supervendedor.dto.response.ClienteResponse;
import com.jfcbxp.supervendedor.dto.response.ProdutoResponse;
import org.springframework.dao.DataAccessResourceFailureException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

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
    private ProdutoRepository produtoRepository;

    @Mock
    private OrcamentoClient client;

    @Mock
    private CatalogSnapshotService catalogSnapshotService;

    private OrcamentoServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new OrcamentoServiceImpl(clienteRepository, produtoRepository, catalogSnapshotService, client);
    }

    @Test
    void sendsSelectedCompanyAndAuthenticatedSellerWhenCreatingQuote() {
        OrcamentoRequest request = request("P001");
        when(clienteRepository.findFirstByCodigoAndLoja("C001", "01")).thenReturn(new Cliente());
        when(produtoRepository.buscarPorCodigos(any())).thenReturn(List.of(product("P001")));
        when(client.criar(any(ProtheusOrcamentoRequest.class)))
                .thenReturn(Mono.just(OrcamentoResponse.builder().sucesso(true).numero("000123").build()));

        StepVerifier.create(service.criar("V001", request))
                .assertNext(response -> assertEquals("000123", response.getNumero()))
                .verifyComplete();

        ArgumentCaptor<ProtheusOrcamentoRequest> captor = ArgumentCaptor.forClass(ProtheusOrcamentoRequest.class);
        verify(client).criar(captor.capture());
        assertEquals("V001", captor.getValue().getCodigoVendedor());
        assertEquals("08", captor.getValue().getEmpresa());
        assertEquals("P001", captor.getValue().getItens().get(0).getCodigoProduto());
        assertEquals(new BigDecimal("1.68"), captor.getValue().getItens().get(0).getQuantidade());
    }

    @Test
    void roundsRequestedQuantityUpToTheNextSaleLot() {
        OrcamentoRequest request = requestWithoutCustomer("P001");
        request.getItens().get(0).setQuantidade(new BigDecimal("2"));
        when(produtoRepository.buscarPorCodigos(any())).thenReturn(List.of(product("P001")));
        when(client.criar(any(ProtheusOrcamentoRequest.class)))
                .thenReturn(Mono.just(OrcamentoResponse.builder().sucesso(true).numero("000124").build()));

        StepVerifier.create(service.criar("V001", request))
                .assertNext(response -> assertEquals("000124", response.getNumero()))
                .verifyComplete();

        ArgumentCaptor<ProtheusOrcamentoRequest> captor = ArgumentCaptor.forClass(ProtheusOrcamentoRequest.class);
        verify(client).criar(captor.capture());
        assertEquals(new BigDecimal("3.36"), captor.getValue().getItens().get(0).getQuantidade());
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

        StepVerifier.create(service.criar("V001", request))
                .expectError(BusinessException.class)
                .verify();

        verify(client, never()).criar(any(ProtheusOrcamentoRequest.class));
        verify(produtoRepository, never()).buscarPorCodigos(any());
    }

    @Test
    void rejectsUnsupportedCompanyBeforeLookingUpProducts() {
        OrcamentoRequest request = requestWithoutCustomer("P001");
        request.setEmpresa("99");

        StepVerifier.create(service.criar("V001", request))
                .expectError(BusinessException.class)
                .verify();

        verify(produtoRepository, never()).buscarPorCodigos(any());
        verify(client, never()).criar(any(ProtheusOrcamentoRequest.class));
    }

    @Test
    void createsQuoteUsingSnapshotWhenDatabaseIsUnavailable() {
        when(clienteRepository.findFirstByCodigoAndLoja("C001", "01"))
                .thenThrow(new DataAccessResourceFailureException("SQL indisponível"));
        ClienteResponse customer = ClienteResponse.builder().codigo("C001").loja("01").build();
        ProdutoResponse product = ProdutoResponse.builder()
                .codigo("P001")
                .fatorVenda(new BigDecimal("1.68"))
                .build();
        when(catalogSnapshotService.getSnapshot()).thenReturn(Optional.of(new CatalogSnapshot(
                List.of(new CatalogSnapshot.CachedProduct(product, "produto p001", true)),
                List.of(customer),
                java.time.Instant.parse("2025-01-01T06:00:00Z")
        )));
        when(client.criar(any(ProtheusOrcamentoRequest.class)))
                .thenReturn(Mono.just(OrcamentoResponse.builder().sucesso(true).numero("000125").build()));

        StepVerifier.create(service.criar("V001", request("P001")))
                .assertNext(response -> assertEquals("000125", response.getNumero()))
                .verifyComplete();

        ArgumentCaptor<ProtheusOrcamentoRequest> captor = ArgumentCaptor.forClass(ProtheusOrcamentoRequest.class);
        verify(client).criar(captor.capture());
        assertEquals(new BigDecimal("1.68"), captor.getValue().getItens().get(0).getQuantidade());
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
                .empresa("08")
                .itens(java.util.Arrays.stream(productCodes)
                        .map(code -> OrcamentoItemRequest.builder()
                                .codigoProduto(code)
                                .quantidade(BigDecimal.ONE)
                                .build())
                        .toList());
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
            public BigDecimal getFatorVenda() {
                return new BigDecimal("1.68");
            }

            @Override
            public BigDecimal getPreco() {
                return new BigDecimal("12.50");
            }
        };
    }
}
