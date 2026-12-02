package com.jfcbxp.supervendedor.dto.response;

import java.math.BigDecimal;

public record EstoqueProdutoResponse(
        String empresa,
        String armazem,
        BigDecimal fisico,
        BigDecimal reservado,
        BigDecimal disponivel
) {
}
