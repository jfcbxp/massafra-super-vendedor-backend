package com.jfcbxp.supervendedor.repository;

import com.jfcbxp.supervendedor.domain.Meta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public interface MetaRepository extends JpaRepository<Meta,Integer> {

    @Query(value = "SELECT TOP (1) * FROM dbo.SUPER_VENDEDOR_META " +
            "WHERE CODIGO_VENDEDOR = :codigo AND DATA_INICIAL <= :dataInicio AND DATA_FINAL >= :dataFim " +
            "AND LTRIM(RTRIM(EMPRESA)) = :empresa " +
            "ORDER BY DATA_INICIAL DESC, DATA_FINAL DESC, REC DESC", nativeQuery = true)
    Meta findByCodigoVendedorAndData(
            @Param("codigo") String codigo,
            @Param("dataInicio") LocalDate dataInicio,
            @Param("dataFim") LocalDate dataFim,
            @Param("empresa") String empresa);

}
