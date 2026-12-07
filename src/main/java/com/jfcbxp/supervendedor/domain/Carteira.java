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
@Table(name = "SUPER_VENDEDOR_CARTEIRA_CLIENTES", schema = "dbo")
@AllArgsConstructor
@NoArgsConstructor
public class Carteira implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    @Id
    @Column(name = "REC")
    private Integer id;
    @Column(name = "CODIGO")
    private String codigo;
    @Column(name = "EMPRESA")
    private String empresa;
    @Column(name = "SITUACAO")
    private String situacao;
    @Column(name = "ULTIMO_AGENDAMENTO")
    private LocalDate ultimoAgendamento;
    @Column(name = "CODIGO_VENDEDOR")
    private String codigoVendedor;
    @Column(name = "CODIGO_CLIENTE")
    private String codigoCliente;
    @Column(name = "LOJA_CLIENTE")
    private String lojaCliente;
    @Column(name = "NOME_CLIENTE")
    private String nomeCliente;
    @Column(name = "OBSERVACAO")
    private String observacao;
    @Column(name = "TELEFONE")
    private String telefone;
    @Column(name = "ULTIMO_VENDEDOR")
    private String ultimoCodigoVendedor;
    @Column(name = "ULTIMA_FILIAL")
    private String ultimaEmpresa;
    @Column(name = "ULTIMA_COMPRA")
    private LocalDate ultimaCompra;
    @Column(name = "NASCIMENTO")
    private LocalDate nascimento;
}
