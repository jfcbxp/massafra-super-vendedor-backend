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

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AgendamentoResponse implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private Integer id;
    private String empresa;
    private String situacao;
    @JsonFormat(pattern = "dd/MM/yyyy")
    private LocalDate dataAgendamento;
    private String codigoVendedor;
    private String codigoCliente;
    private String lojaCliente;
    private String nomeCliente;
    private BigDecimal valor;
    private String observacao;
    private String horaInicial;
    private String horaFinal;
    private String telefone;
}
