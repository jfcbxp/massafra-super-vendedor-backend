package com.jfcbxp.supervendedor.repository;

import com.jfcbxp.supervendedor.domain.Carteira;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CarteiraRepository extends JpaRepository<Carteira,Integer> {
    List<Carteira> findByCodigoAndCodigoVendedorOrderByNomeClienteAsc(String codigo, String codigoVendedor);

}
