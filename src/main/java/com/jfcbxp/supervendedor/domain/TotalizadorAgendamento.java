package com.jfcbxp.supervendedor.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "SUPER_VENDEDOR_TOTALIZADOR_AGENDAMENTOS", schema = "dbo")
@AllArgsConstructor
@NoArgsConstructor
public class TotalizadorAgendamento implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    @Id
    @Column(name = "CODIGO_VENDEDOR")
    private String codigoVendedor;
    @Column(name = "DATA_AGENDAMENTO")
    private LocalDate dataAgendamento;
    @Column(name = "TOTAL")
    private Integer total;
    @Column(name = "PREVISTOS")
    private Integer previstos;
    @Column(name = "FALTAS")
    private Integer faltas;
    @Column(name = "CHEGADAS")
    private Integer chegadas;

}
