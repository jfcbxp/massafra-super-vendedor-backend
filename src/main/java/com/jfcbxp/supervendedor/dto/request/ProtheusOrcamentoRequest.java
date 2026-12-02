package com.jfcbxp.supervendedor.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ProtheusOrcamentoRequest implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String empresa;
    private String codigoVendedor;
    private String codigoCliente;
    private String lojaCliente;
    private List<OrcamentoItemRequest> itens;
}
