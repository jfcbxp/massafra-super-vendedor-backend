package com.jfcbxp.supervendedor.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Entity
@Table(name = "SB1010", schema = "dbo")
@AllArgsConstructor
@NoArgsConstructor
public class Produto {
    @Id
    @Column(name = "R_E_C_N_O_")
    private Integer id;
}
