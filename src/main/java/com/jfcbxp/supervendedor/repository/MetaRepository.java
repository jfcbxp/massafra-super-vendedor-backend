package com.jfcbxp.supervendedor.repository;

import com.jfcbxp.supervendedor.domain.Meta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;

@Repository
public interface MetaRepository extends JpaRepository<Meta,Integer> {

    @Query(value = "SELECT * FROM dbo.SUPER_VENDEDOR_META WHERE CODIGO_VENDEDOR = :codigo AND DATA_INICIAL <= :dataInicio AND DATA_FINAL >= :dataFim", nativeQuery = true)
    Meta findByCodigoVendedorAndData(String codigo, LocalDate dataInicio,LocalDate dataFim);

}
