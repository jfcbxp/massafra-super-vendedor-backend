package com.jfcbxp.supervendedor.repository;

import java.math.BigDecimal;

public interface ProdutoBuscaProjection extends ProdutoProjection {
    String getCodigoBarras();
    String getReferencia();
    String getMarca();
    String getCurva();
    BigDecimal getPrecoSaldao();
    BigDecimal getPrecoAvista();
    BigDecimal getPrecoPromocional();
    BigDecimal getEstoqueLoja();
    BigDecimal getEstoqueGalpao();
    BigDecimal getEstoqueCMassafra();
}
