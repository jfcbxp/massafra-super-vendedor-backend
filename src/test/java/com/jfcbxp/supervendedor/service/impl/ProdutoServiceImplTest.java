package com.jfcbxp.supervendedor.service.impl;

import com.jfcbxp.supervendedor.exeption.BusinessException;
import com.jfcbxp.supervendedor.repository.ProdutoBuscaProjection;
import com.jfcbxp.supervendedor.repository.ProdutoEstoqueProjection;
import com.jfcbxp.supervendedor.repository.ProdutoRepository;
import com.jfcbxp.supervendedor.service.catalog.CatalogSnapshot;
import com.jfcbxp.supervendedor.service.catalog.CatalogSnapshotService;
import com.jfcbxp.supervendedor.dto.response.ProdutoResponse;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProdutoServiceImplTest {
    @Mock
    private ProdutoRepository repository;

    @Mock
    private CatalogSnapshotService catalogSnapshotService;

    @InjectMocks
    private ProdutoServiceImpl service;

    @Test
    void trimsProductSearchAndMapsCatalogPricesAndStock() {
        ProdutoBuscaProjection produto = new ProdutoBuscaProjection() {
            @Override
            public String getCodigo() {
                return "P001";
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

            @Override
            public String getCodigoBarras() {
                return "7890001";
            }

            @Override
            public BigDecimal getFatorVenda() {
                return BigDecimal.ONE;
            }

            @Override
            public String getReferencia() {
                return "REF-1";
            }

            @Override
            public String getMarca() {
                return "Massafra";
            }

            @Override
            public String getCurva() {
                return "AA";
            }

            @Override
            public BigDecimal getPrecoSaldao() {
                return new BigDecimal("10.00");
            }

            @Override
            public BigDecimal getPrecoAvista() {
                return new BigDecimal("11.00");
            }

            @Override
            public BigDecimal getPrecoPromocional() {
                return new BigDecimal("9.00");
            }

            @Override
            public BigDecimal getEstoqueLoja() {
                return new BigDecimal("5");
            }

            @Override
            public BigDecimal getEstoqueGalpao() {
                return new BigDecimal("8");
            }

            @Override
            public BigDecimal getEstoqueCMassafra() {
                return new BigDecimal("13");
            }
        };
        ProdutoEstoqueProjection estoque = new ProdutoEstoqueProjection() {
            @Override
            public String getCodigo() {
                return "P001";
            }

            @Override
            public String getEmpresa() {
                return "01";
            }

            @Override
            public String getArmazem() {
                return "02";
            }

            @Override
            public BigDecimal getFisico() {
                return new BigDecimal("10");
            }

            @Override
            public BigDecimal getReservado() {
                return new BigDecimal("2");
            }

            @Override
            public BigDecimal getDisponivel() {
                return new BigDecimal("8");
            }
        };
        PageRequest pageRequest = PageRequest.of(1, 10);
        when(repository.buscarPorPesquisa("anel", pageRequest))
                .thenReturn(new PageImpl<>(List.of(produto), pageRequest, 11));
        when(repository.buscarEstoquesPorCodigos(List.of("P001"))).thenReturn(List.of(estoque));

        StepVerifier.create(service.buscarPorPesquisa(" anel ", 1, 10))
                .assertNext(result -> {
                    org.junit.jupiter.api.Assertions.assertEquals(1, result.page());
                    org.junit.jupiter.api.Assertions.assertEquals(10, result.size());
                    org.junit.jupiter.api.Assertions.assertEquals(11, result.totalElements());
                    org.junit.jupiter.api.Assertions.assertEquals(2, result.totalPages());
                    org.junit.jupiter.api.Assertions.assertFalse(result.hasNext());
                    org.junit.jupiter.api.Assertions.assertTrue(result.hasPrevious());
                    org.junit.jupiter.api.Assertions.assertEquals("P001", result.content().get(0).getCodigo());
                    org.junit.jupiter.api.Assertions.assertEquals("UN", result.content().get(0).getUnidade());
                    org.junit.jupiter.api.Assertions.assertEquals(
                            new BigDecimal("12.50"),
                            result.content().get(0).getPreco()
                    );
                    org.junit.jupiter.api.Assertions.assertEquals(
                            BigDecimal.ONE,
                            result.content().get(0).getFatorVenda()
                    );
                    org.junit.jupiter.api.Assertions.assertEquals(
                            new BigDecimal("9.00"),
                            result.content().get(0).getPrecoPromocional()
                    );
                    org.junit.jupiter.api.Assertions.assertEquals(1, result.content().get(0).getEstoques().size());
                    org.junit.jupiter.api.Assertions.assertEquals(
                            new BigDecimal("8"),
                            result.content().get(0).getEstoques().get(0).disponivel()
                    );
                })
                .verifyComplete();

        verify(repository).buscarPorPesquisa("anel", pageRequest);
        verify(repository).buscarEstoquesPorCodigos(List.of("P001"));
    }

    @Test
    void rejectsTooShortSearchTerm() {
        StepVerifier.create(service.buscarPorPesquisa("a", 0, 10))
                .expectError(BusinessException.class)
                .verify();

        verify(repository, never()).buscarPorPesquisa(org.mockito.ArgumentMatchers.eq("a"), org.mockito.ArgumentMatchers.any());
    }

    @Test
    void rejectsPageSizesAboveServerLimit() {
        StepVerifier.create(service.buscarPorPesquisa("anel", 0, 51))
                .expectError(BusinessException.class)
                .verify();

        verify(repository, never()).buscarPorPesquisa(
                org.mockito.ArgumentMatchers.anyString(),
                org.mockito.ArgumentMatchers.any()
        );
    }

    @Test
    void searchesPartialProductTermsFromSnapshotWhenDatabaseIsUnavailable() {
        when(repository.buscarPorPesquisa("anel", PageRequest.of(0, 10)))
                .thenThrow(new DataAccessResourceFailureException("SQL indisponível"));
        ProdutoResponse product = ProdutoResponse.builder().codigo("P001").descricao("Anel dourado").build();
        CatalogSnapshot snapshot = new CatalogSnapshot(
                List.of(new CatalogSnapshot.CachedProduct(product, "anel dourado ref-1", true)),
                List.of(),
                java.time.Instant.parse("2025-01-01T06:00:00Z")
        );
        when(catalogSnapshotService.getSnapshot()).thenReturn(Optional.of(snapshot));

        StepVerifier.create(service.buscarPorPesquisa(" anel ", 0, 10))
                .assertNext(page -> {
                    org.junit.jupiter.api.Assertions.assertEquals(1, page.totalElements());
                    org.junit.jupiter.api.Assertions.assertEquals("P001", page.content().get(0).getCodigo());
                })
                .verifyComplete();
    }
}
