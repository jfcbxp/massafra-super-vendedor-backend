package com.jfcbxp.supervendedor.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class OrcamentoResponse implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private boolean sucesso;
    private String mensagem;
    private String numero;
    private BigDecimal total;
}
