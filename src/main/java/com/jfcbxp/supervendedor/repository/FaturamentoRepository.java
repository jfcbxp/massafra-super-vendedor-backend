package com.jfcbxp.supervendedor.repository;

import com.jfcbxp.supervendedor.domain.Faturamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface FaturamentoRepository extends JpaRepository<Faturamento,Integer> {
    @Query(value = "SELECT * FROM dbo.SUPER_VENDEDOR_FATURAMENTO " +
            "WHERE CODIGO_VENDEDOR = :codigoVendedor AND EMISSAO = :emissao " +
            "AND LTRIM(RTRIM(EMPRESA)) = :empresa", nativeQuery = true)
    List<Faturamento> findByCodigoVendedorAndEmissaoAndEmpresa(
            @Param("codigoVendedor") String codigoVendedor,
            @Param("emissao") LocalDate emissao,
            @Param("empresa") String empresa);

    @Query(value = "select EMISSAO as periodo, count(distinct EMPRESA + '-' + ORCAMENTO) AS total " +
            "from dbo.SUPER_VENDEDOR_FATURAMENTO where CODIGO_VENDEDOR = :codigoVendedor " +
            "and LTRIM(RTRIM(EMPRESA)) = :empresa and EMISSAO between :dataInicial and :dataFinal " +
            "GROUP BY EMISSAO ORDER BY EMISSAO", nativeQuery = true)
    List<FaturamentoProgressProjection> contarByCodigoVendedorAndEmissao(
            @Param("codigoVendedor") String codigoVendedor,
            @Param("empresa") String empresa,
            @Param("dataInicial") LocalDate dataInicial,
            @Param("dataFinal") LocalDate dataFinal);

    @Query(value = "select COUNT(distinct EMPRESA + '-' + ORCAMENTO) AS qtd, SUM(TOTAL) AS total, SUM(VALOR_NCC) AS credito " +
            "from dbo.SUPER_VENDEDOR_FATURAMENTO where CODIGO_VENDEDOR = :codigoVendedor " +
            "and LTRIM(RTRIM(EMPRESA)) = :empresa and EMISSAO between :dataInicial and :dataFinal", nativeQuery = true)
    TotalizadorFaturamentoProjection totalizarByCodigoVendedorAndEmissao(
            @Param("codigoVendedor") String codigoVendedor,
            @Param("empresa") String empresa,
            @Param("dataInicial") LocalDate dataInicial,
            @Param("dataFinal") LocalDate dataFinal);

}
