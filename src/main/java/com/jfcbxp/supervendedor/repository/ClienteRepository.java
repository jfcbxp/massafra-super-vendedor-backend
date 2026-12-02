package com.jfcbxp.supervendedor.repository;

import com.jfcbxp.supervendedor.domain.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente,Integer> {
    @Query(value = "SELECT TOP 10 * FROM CLIENTE WHERE CODIGO = :pesquisa OR CGC = :pesquisa OR NOME LIKE CONCAT('%', :pesquisa,'%') OR TELEFONE LIKE CONCAT('%', :pesquisa) OR EMAIL LIKE  CONCAT(:pesquisa,'%')  ORDER BY NOME",nativeQuery = true)
    List<Cliente> findByPesquisa(String pesquisa);
}
