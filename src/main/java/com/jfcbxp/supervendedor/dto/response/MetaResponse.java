package com.jfcbxp.supervendedor.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class MetaResponse implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private Integer id;
    private String empresa;
    private String tipoVendedor;
    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate dataInicial;
    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate dataFinal;
    private String codigoVendedor;
    private String codigo;
    private Integer dias;
    private BigDecimal metaValor;
    private BigDecimal metaProspecto;
    private BigDecimal metaQuantidadePecas;
    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate dataAtualizacao;
    private String horaAtualizacao;
    private Integer quantidadeProspectos;
    private Integer quantidadeReativos;
    private BigDecimal ticketMedio;
    private Integer quantidadeVendas;
    private Integer quantidadeItens;
    private BigDecimal totalVendido;
    private Integer quantidadeDevolvido;
    private BigDecimal totalDevolvido;
    private BigDecimal totalComissao;
    private Integer quantidadeCarteira;
    private Integer quantidadeClientes;
    private BigDecimal atendimentoPercentual;
    private Integer quantidadeCessados;
    private BigDecimal saldoBase;
    private Integer diasTrabalhados;

    public long getProgressoPeriodo() {
        if (dataInicial == null || dataFinal == null || dataFinal.isBefore(dataInicial)) {
            return 0;
        }

        long totalDays = ChronoUnit.DAYS.between(dataInicial, dataFinal);
        if (totalDays == 0) {
            return LocalDate.now().isBefore(dataInicial) ? 0 : 100;
        }

        long elapsedDays = ChronoUnit.DAYS.between(dataInicial, LocalDate.now());
        return Math.max(0, Math.min(100, elapsedDays * 100 / totalDays));
    }
}
