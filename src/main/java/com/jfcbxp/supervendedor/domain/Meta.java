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
@Table(name = "SUPER_VENDEDOR_META", schema = "dbo")
@AllArgsConstructor
@NoArgsConstructor
public class Meta implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    @Id
    @Column(name = "REC")
    private Integer id;
    @Column(name = "EMPRESA")
    private String empresa;
    @Column(name = "TIPO_VENDEDOR")
    private String tipoVendedor;
    @Column(name = "DATA_INICIAL")
    private LocalDate dataInicial;
    @Column(name = "DATA_FINAL")
    private LocalDate dataFinal;
    @Column(name = "CODIGO_VENDEDOR")
    private String codigoVendedor;
    @Column(name = "CODIGO")
    private String codigo;
    @Column(name = "DIAS")
    private Integer dias;
    @Column(name = "META_ESPECIFICA")
    private BigDecimal metaValor;
    @Column(name = "META_PROSPECTO")
    private BigDecimal metaProspecto;
    @Column(name = "META_QTD_PECAS")
    private BigDecimal metaQuantidadePecas;
    @Column(name = "DATA_ATUALIZACAO")
    private LocalDate dataAtualizacao;
    @Column(name = "HORA_ATUALIZACAO")
    private String horaAtualizacao;
    @Column(name = "QUANTIDADE_PROSPECTOS")
    private Integer quantidadeProspectos;
    @Column(name = "QUANTIDADE_REATIVOS")
    private Integer quantidadeReativos;
    @Column(name = "SALDO_BASE")
    private BigDecimal saldoBase;
    @Column(name = "DIAS_TRABALHADOS")
    private Integer diasTrabalhados;
    @Column(name = "TICKET_MEDIO")
    private BigDecimal ticketMedio;
    @Column(name = "QUANTIDADE_VENDAS")
    private Integer quantidadeVendas;
    @Column(name = "QUANTIDADE_ITENS")
    private Integer quantidadeItens;
    @Column(name = "VALOR_VENDIDO")
    private BigDecimal totalVendido;
    @Column(name = "QUANTIDADE_DEVOLVIDO")
    private Integer quantidadeDevolvido;
    @Column(name = "VALOR_DEVOLVIDO")
    private BigDecimal totalDevolvido;
    @Column(name = "VALOR_COMISSAO")
    private BigDecimal totalComissao;
    @Column(name = "QTD_CARTEIRA")
    private Integer quantidadeCarteira;
    @Column(name = "QTD_CLIENTES")
    private Integer quantidadeClientes;
    @Column(name = "ATENDIMENTO_PERCENTUAL")
    private BigDecimal atendimentoPercentual;
    @Column(name = "QUANTIDADE_CESSADOS")
    private Integer quantidadeCessados;
}
