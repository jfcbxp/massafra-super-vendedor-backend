package com.jfcbxp.supervendedor.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProdutoResponse implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String codigo;
    private String descricao;
    private String unidade;
    private BigDecimal preco;
    private String codigoBarras;
    private BigDecimal fatorVenda;
    private String referencia;
    private String marca;
    private String curva;
    private BigDecimal precoSaldao;
    private BigDecimal precoAvista;
    private BigDecimal precoPromocional;
    private BigDecimal estoqueLoja;
    private BigDecimal estoqueGalpao;
    private BigDecimal estoqueCMassafra;
    private List<EstoqueProdutoResponse> estoques;
}
