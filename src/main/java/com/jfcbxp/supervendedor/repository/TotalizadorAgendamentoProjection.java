package com.jfcbxp.supervendedor.repository;

public interface TotalizadorAgendamentoProjection {
    Integer getTotal();
    Integer getPrevistos();
    Integer getFaltas();
    Integer getChegadas();
}