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
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "SUPER_VENDEDOR_AGENDAMENTOS", schema = "dbo")
@AllArgsConstructor
@NoArgsConstructor
public class Agendamento implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    @Id
    @Column(name = "REC")
    private Integer id;
    @Column(name = "EMPRESA")
    private String empresa;
    @Column(name = "SITUACAO")
    private String situacao;
    @Column(name = "DATA_AGENDAMENTO")
    private LocalDate dataAgendamento;
    @Column(name = "CODIGO_VENDEDOR")
    private String codigoVendedor;
    @Column(name = "CODIGO_CLIENTE")
    private String codigoCliente;
    @Column(name = "LOJA_CLIENTE")
    private String lojaCliente;
    @Column(name = "NOME_CLIENTE")
    private String nomeCliente;
    @Column(name = "VALOR")
    private BigDecimal valor;
    @Column(name = "OBSERVACAO")
    private String observacao;
    @Column(name = "HORA_INICIAL")
    private String horaInicial;
    @Column(name = "HORA_FINAL")
    private String horaFinal;
    @Column(name = "TELEFONE")
    private String telefone;

}
