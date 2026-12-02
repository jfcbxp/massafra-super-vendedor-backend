package com.jfcbxp.supervendedor.repository;

import java.math.BigDecimal;

public interface TotalizadorFaturamentoProjection {
    BigDecimal getQtd();
    BigDecimal getTotal();
    BigDecimal getCredito();
}