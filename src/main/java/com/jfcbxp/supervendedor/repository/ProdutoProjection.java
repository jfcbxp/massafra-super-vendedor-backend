package com.jfcbxp.supervendedor.repository;

import java.math.BigDecimal;

public interface ProdutoProjection {
    String getCodigo();
    String getDescricao();
    String getUnidade();
    BigDecimal getFatorVenda();
    BigDecimal getPreco();
}
