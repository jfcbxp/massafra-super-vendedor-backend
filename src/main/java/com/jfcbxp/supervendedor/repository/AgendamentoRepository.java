package com.jfcbxp.supervendedor.repository;

import com.jfcbxp.supervendedor.domain.Agendamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AgendamentoRepository extends JpaRepository<Agendamento,Integer> {
    List<Agendamento> findByCodigoVendedorAndDataAgendamentoOrderByHoraInicial(String codigoVendedor, LocalDate dataAgendamento);

}
