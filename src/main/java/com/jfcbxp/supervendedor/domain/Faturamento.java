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
@Table(name = "SUPER_VENDEDOR_FATURAMENTO", schema = "dbo")
@AllArgsConstructor
@NoArgsConstructor
public class Faturamento implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    @Id
    @Column(name = "REC")
    private Integer id;
    @Column(name = "ORCAMENTO")
    private String orcamento;
    @Column(name = "EMPRESA")
    private String empresa;
    @Column(name = "TIPO_ORCAMENTO")
    private String tipoOrcamento;
    @Column(name = "EMISSAO")
    private LocalDate emissao;
    @Column(name = "CODIGO_VENDEDOR")
    private String codigoVendedor;
    @Column(name = "CODIGO_CLIENTE")
    private String codigoCliente;
    @Column(name = "LOJA_CLIENTE")
    private String lojaCliente;
    @Column(name = "NOME_CLIENTE")
    private String nomeCliente;
    @Column(name = "NOTA_FISCAL")
    private String observacao;
    @Column(name = "SERIE")
    private String serie;
    @Column(name = "TELEFONE")
    private String telefone;
    @Column(name = "TOTAL")
    private BigDecimal total;
    @Column(name = "FRETE")
    private BigDecimal frete;
    @Column(name = "VALOR_RA")
    private BigDecimal valorRA;
    @Column(name = "VALOR_NCC")
    private BigDecimal valorNCC;
    @Column(name = "FORMA_PAGAMENTO")
    private String formaPagamento;

}
