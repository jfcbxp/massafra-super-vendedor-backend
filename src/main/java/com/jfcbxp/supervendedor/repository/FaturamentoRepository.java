package com.jfcbxp.supervendedor.repository;

import com.jfcbxp.supervendedor.domain.Faturamento;
import com.jfcbxp.supervendedor.dto.response.TotalizadorFaturamentoResponse;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface FaturamentoRepository extends JpaRepository<Faturamento,Integer> {
    List<Faturamento> findByCodigoVendedorAndEmissao(String codigoVendedor, LocalDate emissao);

    @Query(value = "select EMISSAO as periodo, count(distinct concat(EMPRESA, '-', ORCAMENTO)) AS total from dbo.SUPER_VENDEDOR_FATURAMENTO where CODIGO_VENDEDOR = :codigoVendedor and EMISSAO between :dataInicial and :dataFinal GROUP BY EMISSAO ORDER BY EMISSAO", nativeQuery = true)
    List<FaturamentoProgressProjection> contarByCodigoVendedorAndEmissao(String codigoVendedor, LocalDate dataInicial, LocalDate dataFinal);

    @Query(value = "select COUNT(distinct concat(EMPRESA, '-', ORCAMENTO)) AS qtd, SUM(TOTAL) AS total, SUM(VALOR_NCC) AS credito " +
            "from dbo.SUPER_VENDEDOR_FATURAMENTO where CODIGO_VENDEDOR = :codigoVendedor " +
            "and EMISSAO between :dataInicial and :dataFinal", nativeQuery = true)
    TotalizadorFaturamentoProjection totalizarByCodigoVendedorAndEmissao(String codigoVendedor, LocalDate dataInicial, LocalDate dataFinal);

}
