CREATE OR ALTER VIEW dbo.SUPER_VENDEDOR_FATURAMENTO AS
WITH SE5_RA AS (
    -- Créditos do tipo RA por nota fiscal
    SELECT
        E5_FILIAL,
        E5_NUMERO,
        E5_PREFIXO,
        SUM(E5_VALOR) AS VALOR_RA
    FROM dbo.SE5010 WITH (NOLOCK)
    WHERE E5_TIPO    = 'CR'
      AND E5_PARCELA = '001'
      AND E5_DOCUMEN LIKE '%RA%'
      AND D_E_L_E_T_ = ' '
    GROUP BY E5_FILIAL, E5_NUMERO, E5_PREFIXO
),
SE5_NCC AS (
    -- Créditos do tipo NCC por nota fiscal
    SELECT
        E5_FILIAL,
        E5_NUMERO,
        E5_PREFIXO,
        SUM(E5_VALOR) AS VALOR_NCC
    FROM dbo.SE5010 WITH (NOLOCK)
    WHERE E5_TIPO    = 'CR'
      AND E5_PARCELA = '001'
      AND E5_DOCUMEN LIKE '%NCC%'
      AND D_E_L_E_T_ = ' '
    GROUP BY E5_FILIAL, E5_NUMERO, E5_PREFIXO
),
SE5_DEV AS (
    -- Devoluções RA sem estorno (E5_TIPODOC <> 'ES')
    SELECT
        E5_FILIAL, E5_CLIFOR, E5_LOJA, E5_NUMERO, E5_PREFIXO,
        SUM(E5_VALOR) AS E5_VALOR
    FROM dbo.SE5010 WITH (NOLOCK)
    WHERE E5_DOCUMEN LIKE '%RA%'
      AND D_E_L_E_T_ = ' '
      AND E5_TIPODOC NOT IN ('ES')
    GROUP BY E5_FILIAL, E5_CLIFOR, E5_LOJA, E5_NUMERO, E5_PREFIXO
),
SE5_ES AS (
    -- Devoluções RA com estorno (E5_TIPODOC = 'ES')
    SELECT
        E5_FILIAL, E5_CLIFOR, E5_LOJA, E5_NUMERO, E5_PREFIXO,
        SUM(E5_VALOR) AS E5_VALOR
    FROM dbo.SE5010 WITH (NOLOCK)
    WHERE E5_DOCUMEN LIKE '%RA%'
      AND D_E_L_E_T_ = ' '
      AND E5_TIPODOC IN ('ES')
    GROUP BY E5_FILIAL, E5_CLIFOR, E5_LOJA, E5_NUMERO, E5_PREFIXO
),
BASE AS (
    -- Bloco 1: pagamentos normais via SL4 (PDV)
    SELECT
        SL1.L1_FILIAL                        AS EMPRESA,
        SL1.L1_NUM                           AS ORCAMENTO,
        SL1.L1_TIPOORC                       AS TIPO_ORCAMENTO,
        SA1.A1_COD,
        SA1.A1_LOJA,
        SA1.A1_NOME,
        SA1.A1_TEL,
        SA1.A1_DDD,
        SL1.L1_DOC                           AS F2_DOC,
        SL1.L1_SERIE                         AS F2_SERIE,
        SL1.L1_EMISNF                        AS F2_EMISSAO,
        CASE
            WHEN (SL1.L1_DESPESA + SL1.L1_FRETE) = 0
                THEN SL4.L4_VALOR - SL4.L4_TROCO
            ELSE (SL4.L4_VALOR - SL4.L4_TROCO)
                 - ((SL4.L4_VALOR - SL4.L4_TROCO)
                 * ((SL1.L1_DESPESA + SL1.L1_FRETE) / SL1.L1_VLRLIQ))
        END                                  AS F2_VALFAT,
        SA3.A3_COD                           AS CODIGO_VENDEDOR,
        SA1.A1_MCOMPRA,
        SA1.A1_LC,
        SL1.L1_FORMPG,
        SL1.L1_FRETE   / SL1.L1_PARCELA     AS FRETE,
        SL1.L1_DESPESA / SL1.L1_PARCELA     AS DESPESA,
        SL1.R_E_C_N_O_                       AS REC
    FROM dbo.SL1010 AS SL1 WITH (NOLOCK)
    LEFT JOIN dbo.SA1010 AS SA1 WITH (NOLOCK)
        ON  SA1.A1_FILIAL  = '    '
        AND SA1.A1_COD     = SL1.L1_CLIENTE
        AND SA1.A1_LOJA    = SL1.L1_LOJA
        AND SA1.D_E_L_E_T_ = ' '
    LEFT JOIN dbo.SA3010 AS SA3 WITH (NOLOCK)
        ON  SA3.A3_COD     = SL1.L1_VEND
        AND SA3.D_E_L_E_T_ = ' '
    LEFT JOIN dbo.SL4010 AS SL4 WITH (NOLOCK)
        ON  SL4.L4_FILIAL  = SL1.L1_FILIAL
        AND SL4.L4_NUM     = SL1.L1_NUM
        AND SL4.D_E_L_E_T_ = ''
    WHERE SL1.L1_DOC       <> ''
      AND SL1.D_E_L_E_T_   = ''
      AND SL1.L1_CLIENTE   <> 'A03686'

    UNION ALL

    -- Bloco 2: devoluções RA sem estorno
    SELECT
        SL1.L1_FILIAL                        AS EMPRESA,
        SL1.L1_NUM                           AS ORCAMENTO,
        SL1.L1_TIPOORC                       AS TIPO_ORCAMENTO,
        SA1.A1_COD,
        SA1.A1_LOJA,
        SA1.A1_NOME,
        SA1.A1_TEL,
        SA1.A1_DDD,
        SL1.L1_DOC                           AS F2_DOC,
        SL1.L1_SERIE                         AS F2_SERIE,
        SL1.L1_EMISNF                        AS F2_EMISSAO,
        SE5.E5_VALOR
        - SE5.E5_VALOR * ((SL1.L1_DESPESA + SL1.L1_FRETE) / SL1.L1_VLRLIQ)
                                             AS F2_VALFAT,
        SA3.A3_COD                           AS CODIGO_VENDEDOR,
        SA1.A1_MCOMPRA,
        SA1.A1_LC,
        SL1.L1_FORMPG,
        0                                    AS FRETE,
        0                                    AS DESPESA,
        SL1.R_E_C_N_O_                       AS REC
    FROM dbo.SL1010 AS SL1 WITH (NOLOCK)
    INNER JOIN SE5_DEV AS SE5
        ON  SE5.E5_FILIAL  = SL1.L1_FILIAL
        AND SE5.E5_CLIFOR  = SL1.L1_CLIENTE
        AND SE5.E5_LOJA    = SL1.L1_LOJA
        AND SE5.E5_NUMERO  = SL1.L1_DOC
        AND SE5.E5_PREFIXO = SL1.L1_SERIE
        AND SL1.L1_CREDITO > 0
    LEFT JOIN dbo.SA1010 AS SA1 WITH (NOLOCK)
        ON  SA1.A1_FILIAL  = '    '
        AND SA1.A1_COD     = SL1.L1_CLIENTE
        AND SA1.A1_LOJA    = SL1.L1_LOJA
        AND SA1.D_E_L_E_T_ = ' '
    LEFT JOIN dbo.SA3010 AS SA3 WITH (NOLOCK)
        ON  SA3.A3_COD     = SL1.L1_VEND
        AND SA3.D_E_L_E_T_ = ' '

    UNION ALL

    -- Bloco 3: devoluções ES (estorno) — valor negativo
    SELECT
        SL1.L1_FILIAL                        AS EMPRESA,
        SL1.L1_NUM                           AS ORCAMENTO,
        SL1.L1_TIPOORC                       AS TIPO_ORCAMENTO,
        SA1.A1_COD,
        SA1.A1_LOJA,
        SA1.A1_NOME,
        SA1.A1_TEL,
        SA1.A1_DDD,
        SL1.L1_DOC                           AS F2_DOC,
        SL1.L1_SERIE                         AS F2_SERIE,
        SL1.L1_EMISNF                        AS F2_EMISSAO,
        (SE5_1.E5_VALOR
        - SE5_1.E5_VALOR * ((SL1.L1_DESPESA + SL1.L1_FRETE) / SL1.L1_VLRLIQ))
        * -1                                 AS F2_VALFAT,
        SA3.A3_COD                           AS CODIGO_VENDEDOR,
        SA1.A1_MCOMPRA,
        SA1.A1_LC,
        SL1.L1_FORMPG,
        SL1.L1_FRETE   / SL1.L1_PARCELA     AS FRETE,
        SL1.L1_DESPESA                       AS DESPESA,
        SL1.R_E_C_N_O_                       AS REC
    FROM dbo.SL1010 AS SL1 WITH (NOLOCK)
    INNER JOIN SE5_ES AS SE5_1
        ON  SE5_1.E5_FILIAL  = SL1.L1_FILIAL
        AND SE5_1.E5_CLIFOR  = SL1.L1_CLIENTE
        AND SE5_1.E5_LOJA    = SL1.L1_LOJA
        AND SE5_1.E5_NUMERO  = SL1.L1_DOC
        AND SE5_1.E5_PREFIXO = SL1.L1_SERIE
        AND SL1.L1_CREDITO   > 0
    LEFT JOIN dbo.SA1010 AS SA1 WITH (NOLOCK)
        ON  SA1.A1_FILIAL  = '    '
        AND SA1.A1_COD     = SL1.L1_CLIENTE
        AND SA1.A1_LOJA    = SL1.L1_LOJA
        AND SA1.D_E_L_E_T_ = ' '
    LEFT JOIN dbo.SA3010 AS SA3 WITH (NOLOCK)
        ON  SA3.A3_COD     = SL1.L1_VEND
        AND SA3.D_E_L_E_T_ = ' '
)
SELECT
    B.EMPRESA,
    B.ORCAMENTO,
    CASE B.TIPO_ORCAMENTO
        WHEN '1' THEN 'Normal'
        WHEN '2' THEN 'Troca'
        WHEN '3' THEN 'Material de Apoio'
        WHEN '4' THEN 'Brinde'
        WHEN '5' THEN 'Pagamento de Titulos'
        WHEN '7' THEN 'Devolução'
        WHEN '8' THEN 'Venda Externa'
        WHEN '9' THEN 'Varejo'
        WHEN '0' THEN 'Remessa Venda Externa'
        WHEN 'A' THEN 'Troca Venda Externa'
        WHEN 'E' THEN 'Ecommerce'
        WHEN 'O' THEN 'Whatsapp'
        ELSE B.TIPO_ORCAMENTO
    END                                          AS TIPO_ORCAMENTO,
    B.A1_COD                                     AS CODIGO_CLIENTE,
    B.A1_LOJA                                    AS LOJA_CLIENTE,
    RTRIM(B.A1_NOME)                             AS NOME_CLIENTE,
    RTRIM(B.A1_DDD + B.A1_TEL)                  AS TELEFONE,
    B.F2_DOC                                     AS NOTA_FISCAL,
    B.F2_SERIE                                   AS SERIE,
    CAST(B.F2_EMISSAO AS DATE)                   AS EMISSAO,
    SUM(ISNULL(B.F2_VALFAT, 0))                  AS TOTAL,
    B.CODIGO_VENDEDOR,
    CASE
        WHEN B.L1_FORMPG = '' AND ISNULL(RA.VALOR_RA,  0) > 0 THEN 'RA'
        WHEN B.L1_FORMPG = '' AND ISNULL(NCC.VALOR_NCC, 0) > 0 THEN 'NCC'
        ELSE B.L1_FORMPG
    END                                          AS FORMA_PAGAMENTO,
    ISNULL(RA.VALOR_RA,   0)                     AS VALOR_RA,
    ISNULL(NCC.VALOR_NCC, 0)                     AS VALOR_NCC,
    SUM(B.FRETE + B.DESPESA)                     AS FRETE,
    B.REC
FROM BASE AS B
LEFT JOIN SE5_RA  AS RA  ON  RA.E5_FILIAL  = B.EMPRESA
                         AND RA.E5_NUMERO  = B.F2_DOC
                         AND RA.E5_PREFIXO = B.F2_SERIE
LEFT JOIN SE5_NCC AS NCC ON NCC.E5_FILIAL  = B.EMPRESA
                         AND NCC.E5_NUMERO  = B.F2_DOC
                         AND NCC.E5_PREFIXO = B.F2_SERIE
GROUP BY
    B.EMPRESA, B.ORCAMENTO, B.TIPO_ORCAMENTO,
    B.A1_COD, B.A1_LOJA, B.A1_NOME, B.A1_TEL, B.A1_DDD,
    B.F2_DOC, B.F2_SERIE, B.F2_EMISSAO,
    B.CODIGO_VENDEDOR, B.A1_MCOMPRA, B.A1_LC,
    B.L1_FORMPG, B.REC,
    RA.VALOR_RA, NCC.VALOR_NCC
