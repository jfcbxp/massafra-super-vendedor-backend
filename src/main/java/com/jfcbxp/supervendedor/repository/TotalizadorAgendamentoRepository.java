package com.jfcbxp.supervendedor.repository;

import com.jfcbxp.supervendedor.domain.TotalizadorAgendamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public interface TotalizadorAgendamentoRepository extends JpaRepository<TotalizadorAgendamento,String> {

    @Query(value = "select SUM(TOTAL) AS total, SUM(PREVISTOS) AS previstos, SUM(FALTAS) AS faltas, SUM(CHEGADAS) AS chegadas " +
            " from dbo.SUPER_VENDEDOR_TOTALIZADOR_AGENDAMENTOS where CODIGO_VENDEDOR = :codigoVendedor " +
            " and DATA_AGENDAMENTO between :dataInicial and :dataFinal ",nativeQuery = true)
    TotalizadorAgendamentoProjection totalizarByCodigoVendedorAndDataAgendamento(String codigoVendedor, LocalDate dataInicial, LocalDate dataFinal);

}
