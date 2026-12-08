package com.jfcbxp.supervendedor.repository;

import com.jfcbxp.supervendedor.domain.Produto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface ProdutoRepository extends JpaRepository<Produto, Integer> {
    @Query(value = """
            SELECT
                P.CODIGO AS codigo,
                P.DESCRICAO AS descricao,
                P.UNIDADE AS unidade,
                P.PRECO_TABELA AS preco,
                P.CODIGO_BARRAS AS codigoBarras,
                P.FATOR_VENDA AS fatorVenda,
                P.REFERENCIA AS referencia,
                P.MARCA AS marca,
                P.CURVA AS curva,
                P.PRECO_SALDAO AS precoSaldao,
                P.PRECO_AVISTA AS precoAvista,
                P.PRECO_PROMOCIONAL AS precoPromocional,
                P.ESTOQUE_LOJA AS estoqueLoja,
                P.ESTOQUE_GALPAO AS estoqueGalpao,
                P.ESTOQUE_CMASSAFRA AS estoqueCMassafra
            FROM dbo.SUPER_VENDEDOR_PRODUTOS P
            WHERE P.PRECO_TABELA > 0
                AND P.PESQUISA LIKE CONCAT('%', :pesquisa, '%')
                AND EXISTS (
                    SELECT 1
                    FROM dbo.SB1010 B1
                    WHERE RTRIM(B1.B1_COD) = P.CODIGO
                        AND B1.D_E_L_E_T_ = ''
                        AND B1.B1_TIPO IN ('PA', 'ME')
                        AND B1.B1_MSBLQL <> '1'
                )
            ORDER BY P.DESCRICAO, P.CODIGO
            """,
            countQuery = """
                    SELECT COUNT(*)
                    FROM dbo.SUPER_VENDEDOR_PRODUTOS P
                    WHERE P.PRECO_TABELA > 0
                        AND P.PESQUISA LIKE CONCAT('%', :pesquisa, '%')
                        AND EXISTS (
                            SELECT 1
                            FROM dbo.SB1010 B1
                            WHERE RTRIM(B1.B1_COD) = P.CODIGO
                                AND B1.D_E_L_E_T_ = ''
                                AND B1.B1_TIPO IN ('PA', 'ME')
                                AND B1.B1_MSBLQL <> '1'
                        )
                    """,
            nativeQuery = true)
    Page<ProdutoBuscaProjection> buscarPorPesquisa(@Param("pesquisa") String pesquisa, Pageable pageable);

    @Query(value = """
            SELECT
                P.CODIGO AS codigo,
                P.DESCRICAO AS descricao,
                P.UNIDADE AS unidade,
                P.PRECO_TABELA AS preco,
                P.CODIGO_BARRAS AS codigoBarras,
                P.FATOR_VENDA AS fatorVenda,
                P.REFERENCIA AS referencia,
                P.MARCA AS marca,
                P.CURVA AS curva,
                P.PRECO_SALDAO AS precoSaldao,
                P.PRECO_AVISTA AS precoAvista,
                P.PRECO_PROMOCIONAL AS precoPromocional,
                P.ESTOQUE_LOJA AS estoqueLoja,
                P.ESTOQUE_GALPAO AS estoqueGalpao,
                P.ESTOQUE_CMASSAFRA AS estoqueCMassafra,
                P.PESQUISA AS pesquisa,
                CASE WHEN EXISTS (
                    SELECT 1
                    FROM dbo.SB1010 B1
                    INNER JOIN dbo.SB0010 B0
                        ON B0.B0_COD = B1.B1_COD
                        AND B0.D_E_L_E_T_ = ' '
                    WHERE RTRIM(B1.B1_COD) = P.CODIGO
                        AND B1.D_E_L_E_T_ = ' '
                        AND B1.B1_LOCPAD <> '99'
                        AND B0.B0_PRV1 > 0
                ) THEN CAST(1 AS bit) ELSE CAST(0 AS bit) END AS disponivelOrcamento
            FROM dbo.SUPER_VENDEDOR_PRODUTOS P
            WHERE P.PRECO_TABELA > 0
                AND EXISTS (
                    SELECT 1
                    FROM dbo.SB1010 B1
                    WHERE RTRIM(B1.B1_COD) = P.CODIGO
                        AND B1.D_E_L_E_T_ = ''
                        AND B1.B1_TIPO IN ('PA', 'ME')
                        AND B1.B1_MSBLQL <> '1'
                )
            ORDER BY P.DESCRICAO, P.CODIGO
            """, nativeQuery = true)
    List<ProdutoCatalogProjection> buscarTodosParaCache();

    @Query(value = """
            SELECT
                CODIGO AS codigo,
                EMPRESA AS empresa,
                ARMAZEM AS armazem,
                FISICO AS fisico,
                RESERVADO AS reservado,
                DISPONIVEL AS disponivel
            FROM dbo.SUPER_VENDEDOR_ESTOQUE_PRODUTOS
            WHERE CODIGO IN (:codigos)
            ORDER BY EMPRESA, ARMAZEM
            """, nativeQuery = true)
    List<ProdutoEstoqueProjection> buscarEstoquesPorCodigos(@Param("codigos") Collection<String> codigos);

    @Query(value = """
            SELECT
                CODIGO AS codigo,
                EMPRESA AS empresa,
                ARMAZEM AS armazem,
                FISICO AS fisico,
                RESERVADO AS reservado,
                DISPONIVEL AS disponivel
            FROM dbo.SUPER_VENDEDOR_ESTOQUE_PRODUTOS
            ORDER BY EMPRESA, ARMAZEM
            """, nativeQuery = true)
    List<ProdutoEstoqueProjection> buscarTodosEstoquesParaCache();

    @Query(value = """
            SELECT
                RTRIM(B1.B1_COD) AS codigo,
                RTRIM(B1.B1_DESC) AS descricao,
                RTRIM(B1.B1_UM) AS unidade,
                B1.B1_LOTVEN AS fatorVenda,
                B0.B0_PRV1 AS preco
            FROM dbo.SB1010 B1
            INNER JOIN dbo.SB0010 B0
                ON B0.B0_COD = B1.B1_COD
                AND B0.D_E_L_E_T_ = ' '
            WHERE B1.D_E_L_E_T_ = ' '
                AND B1.B1_LOCPAD <> '99'
                AND B0.B0_PRV1 > 0
                AND B1.B1_COD IN (:codigos)
            """, nativeQuery = true)
    List<ProdutoProjection> buscarPorCodigos(@Param("codigos") Collection<String> codigos);
}
