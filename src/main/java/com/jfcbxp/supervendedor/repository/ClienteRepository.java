package com.jfcbxp.supervendedor.repository;

import com.jfcbxp.supervendedor.domain.Cliente;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente,Integer> {
    @Query(value = "SELECT TOP 10 * FROM dbo.SUPER_VENDEDOR_CLIENTES WHERE CODIGO = :pesquisa OR CGC = :pesquisa OR NOME LIKE CONCAT('%', :pesquisa,'%') OR TELEFONE LIKE CONCAT('%', :pesquisa) OR EMAIL LIKE  CONCAT(:pesquisa,'%')  ORDER BY NOME",nativeQuery = true)
    List<Cliente> findByPesquisa(String pesquisa);

    @Query(
            value = "SELECT * FROM dbo.SUPER_VENDEDOR_CLIENTES WHERE CODIGO = :pesquisa OR CGC = :pesquisa OR NOME LIKE CONCAT('%', :pesquisa,'%') OR TELEFONE LIKE CONCAT('%', :pesquisa) OR EMAIL LIKE CONCAT(:pesquisa,'%') ORDER BY NOME",
            countQuery = "SELECT COUNT(*) FROM dbo.SUPER_VENDEDOR_CLIENTES WHERE CODIGO = :pesquisa OR CGC = :pesquisa OR NOME LIKE CONCAT('%', :pesquisa,'%') OR TELEFONE LIKE CONCAT('%', :pesquisa) OR EMAIL LIKE CONCAT(:pesquisa,'%')",
            nativeQuery = true
    )
    Page<Cliente> findPageByPesquisa(String pesquisa, Pageable pageable);

    @Query(
            value = "SELECT * FROM dbo.SUPER_VENDEDOR_CLIENTES WHERE REPLACE(REPLACE(REPLACE(LTRIM(RTRIM(CGC)), '.', ''), '-', ''), '/', '') = :documento ORDER BY NOME",
            countQuery = "SELECT COUNT(*) FROM dbo.SUPER_VENDEDOR_CLIENTES WHERE REPLACE(REPLACE(REPLACE(LTRIM(RTRIM(CGC)), '.', ''), '-', ''), '/', '') = :documento",
            nativeQuery = true
    )
    Page<Cliente> findByDocumento(String documento, Pageable pageable);

    Cliente findFirstByCodigoAndLoja(String codigo, String loja);
}
