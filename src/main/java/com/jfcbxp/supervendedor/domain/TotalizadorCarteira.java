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

@Data
@Entity
@Table(name = "SUPER_VENDEDOR_TOTALIZADOR_CARTEIRA", schema = "dbo")
@AllArgsConstructor
@NoArgsConstructor
public class TotalizadorCarteira implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    @Id
    @Column(name = "REC")
    private Integer id;
    @Column(name = "EMPRESA")
    private String empresa;
    @Column(name = "CODIGO_VENDEDOR")
    private String codigoVendedor;
    @Column(name = "CODIGO")
    private String codigo;
    @Column(name = "TOTAL")
    private Integer total;
    @Column(name = "ATIVOS")
    private Integer ativos;
    @Column(name = "PREINATIVOS")
    private Integer preInativos;
    @Column(name = "INATIVOS")
    private Integer inativos;

}
