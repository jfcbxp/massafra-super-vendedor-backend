package com.jfcbxp.supervendedor.repository;

import com.jfcbxp.supervendedor.domain.TotalizadorCarteira;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface TotalizadorCarteiraRepository extends JpaRepository<TotalizadorCarteira,String> {

    @Query(value = "SELECT SUM(TOTAL) AS total, SUM(ATIVOS) AS ativos, SUM(PREINATIVOS) AS preInativos, SUM(INATIVOS) AS inativos " +
            "FROM dbo.SUPER_VENDEDOR_TOTALIZADOR_CARTEIRA WHERE CODIGO = :codigo AND CODIGO_VENDEDOR = :codigoVendedor", nativeQuery = true)
    TotalizadorCarteiraProjection totalizarByCodigoAndCodigoVendedor(String codigo, String codigoVendedor);

}


