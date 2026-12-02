package com.jfcbxp.supervendedor.repository;

import java.time.LocalDate;

public interface FaturamentoProgressProjection {
    LocalDate getPeriodo();
    Integer getTotal();
}
