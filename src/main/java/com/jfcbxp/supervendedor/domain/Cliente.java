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
@Table(name = "SUPER_VENDEDOR_CLIENTES", schema = "dbo")
@AllArgsConstructor
@NoArgsConstructor
public class Cliente implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    @Id
    @Column(name = "REC")
    private Integer id;
    @Column(name = "CODIGO")
    private String codigo;
    @Column(name = "LOJA")
    private String loja;
    @Column(name = "NOME")
    private String nome;
    @Column(name = "NOME_FANTASIA")
    private String nomeFantasia;
    @Column(name = "CGC")
    private String cgc;
    @Column(name = "TELEFONE")
    private String telefone;
    @Column(name = "EMAIL")
    private String email;
}
