package com.jfcbxp.supervendedor.repository;

import com.jfcbxp.supervendedor.domain.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario,Integer> {
    Usuario findByCodigo(String codigo);
}
