package com.jfcbxp.supervendedor.repository;

import com.jfcbxp.supervendedor.domain.Carteira;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CarteiraRepository extends JpaRepository<Carteira,Integer> {
    @Query(value = "SELECT * FROM dbo.SUPER_VENDEDOR_CARTEIRA_CLIENTES " +
            "WHERE CODIGO = :codigo AND CODIGO_VENDEDOR = :codigoVendedor " +
            "AND LTRIM(RTRIM(EMPRESA)) = :empresa ORDER BY NOME_CLIENTE", nativeQuery = true)
    List<Carteira> findByCodigoAndCodigoVendedorAndEmpresa(
            @Param("codigo") String codigo,
            @Param("codigoVendedor") String codigoVendedor,
            @Param("empresa") String empresa);

}
