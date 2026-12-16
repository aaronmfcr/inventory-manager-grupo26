package com.inventario.repository;

import com.inventario.domain.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    Optional<Usuario> findByUsername(String username);

    boolean existsByUsernameIgnoreCase(String username);

    boolean existsByCorreoIgnoreCase(String correo);

    boolean existsByUsernameIgnoreCaseAndIdUsuarioNot(
            String username, Integer idUsuario);

    boolean existsByCorreoIgnoreCaseAndIdUsuarioNot(
            String correo, Integer idUsuario);

    List<Usuario> findAllByOrderByNombreAsc();
}