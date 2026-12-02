package com.jfcbxp.supervendedor.repository;

import java.math.BigDecimal;

public interface ProdutoEstoqueProjection {
    String getCodigo();
    String getEmpresa();
    String getArmazem();
    BigDecimal getFisico();
    BigDecimal getReservado();
    BigDecimal getDisponivel();
}
