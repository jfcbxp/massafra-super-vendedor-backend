package com.jfcbxp.supervendedor.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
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
public class OrcamentoRequest implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private String codigoCliente;

    private String lojaCliente;

    @NotBlank
    private String empresa;

    @NotEmpty
    @Size(max = 50)
    private List<@Valid OrcamentoItemRequest> itens;
}
