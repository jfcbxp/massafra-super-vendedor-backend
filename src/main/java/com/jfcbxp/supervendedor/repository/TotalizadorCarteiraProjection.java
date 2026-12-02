package com.jfcbxp.supervendedor.repository;

public interface TotalizadorCarteiraProjection {
    Integer getTotal();
    Integer getAtivos();
    Integer getPreInativos();
    Integer getInativos();
}
