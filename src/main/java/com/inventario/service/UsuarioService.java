package com.inventario.service;

import com.inventario.domain.Usuario;
import com.inventario.domain.Rol;
import com.inventario.repository.UsuarioRepository;
import com.inventario.repository.RolRepository;
import com.inventario.seguridad.Roles;
import java.time.LocalDateTime;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder) {

        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<Usuario> getUsuarios() {
        return usuarioRepository.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public Usuario getUsuario(Integer id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("usuario.error.noExiste"));
    }

    @Transactional(readOnly = true)
    public List<Rol> getRoles() {
        return rolRepository.findAllByOrderByNombreAsc();
    }

    @Transactional
    public void save(Usuario u, String passwordNueva) {

        validarDatos(u);

        boolean nuevo = u.getIdUsuario() == null;

        Usuario actual;

        if (nuevo) {

            if (usuarioRepository.existsByUsernameIgnoreCase(u.getUsername())) {
                throw new IllegalArgumentException("usuario.error.username");
            }

            if (usuarioRepository.existsByCorreoIgnoreCase(u.getCorreo())) {
                throw new IllegalArgumentException("usuario.error.correo");
            }

            actual = new Usuario();
            actual.setFechaCreacion(LocalDateTime.now());
            actual.setActivo(true);

        } else {

            actual = getUsuario(u.getIdUsuario());

            if (usuarioRepository.existsByUsernameIgnoreCaseAndIdUsuarioNot(
                    u.getUsername(), u.getIdUsuario())) {
                throw new IllegalArgumentException("usuario.error.username");
            }

            if (usuarioRepository.existsByCorreoIgnoreCaseAndIdUsuarioNot(
                    u.getCorreo(), u.getIdUsuario())) {
                throw new IllegalArgumentException("usuario.error.correo");
            }
        }

        if (u.getRol() == null || u.getRol().getIdRol() == null) {
            throw new IllegalArgumentException("usuario.error.rol");
        }

        Rol rol = rolRepository.findById(u.getRol().getIdRol())
                .orElseThrow(() ->
                        new IllegalArgumentException("usuario.error.rol"));

        actual.setNombre(u.getNombre());
        actual.setUsername(u.getUsername());
        actual.setCorreo(u.getCorreo());
        actual.setRol(rol);

        if (nuevo || (passwordNueva != null && !passwordNueva.isBlank())) {
            validarPassword(passwordNueva);
            actual.setPassword(passwordEncoder.encode(passwordNueva));
        }

        usuarioRepository.save(actual);
    }

    @Transactional
    public void cambiarEstado(Integer id, String usernameActual) {

        Usuario u = getUsuario(id);

        if (u.getUsername().equalsIgnoreCase(usernameActual)) {
            throw new IllegalArgumentException("usuario.error.propio");
        }

        u.setActivo(!u.isActivo());

        usuarioRepository.save(u);
    }

    @Transactional
    public void delete(Integer id, String usernameActual) {

        Usuario u = getUsuario(id);

        if (u.getUsername().equalsIgnoreCase(usernameActual)) {
            throw new IllegalArgumentException("usuario.error.propio");
        }

        usuarioRepository.delete(u);
    }

    @Transactional
    public void registrar(Usuario u, String password) {

        validarDatos(u);
        validarPassword(password);

        if (usuarioRepository.existsByUsernameIgnoreCase(u.getUsername())) {
            throw new IllegalArgumentException("usuario.error.username");
        }

        if (usuarioRepository.existsByCorreoIgnoreCase(u.getCorreo())) {
            throw new IllegalArgumentException("usuario.error.correo");
        }

        Rol rol = rolRepository.findByNombre(Roles.ENCARGADO)
                .orElseThrow(() ->
                        new IllegalArgumentException("usuario.error.rol"));

        Usuario nuevo = new Usuario();

        nuevo.setNombre(u.getNombre());
        nuevo.setUsername(u.getUsername());
        nuevo.setCorreo(u.getCorreo());
        nuevo.setPassword(passwordEncoder.encode(password));
        nuevo.setRol(rol);
        nuevo.setActivo(false);
        nuevo.setFechaCreacion(LocalDateTime.now());

        usuarioRepository.save(nuevo);
    }

    private void validarDatos(Usuario u) {

        if (u.getNombre() == null || u.getNombre().isBlank()
                || u.getUsername() == null || u.getUsername().isBlank()
                || u.getCorreo() == null || u.getCorreo().isBlank()) {

            throw new IllegalArgumentException("usuario.error.datos");
        }

        u.setNombre(u.getNombre().trim());
        u.setUsername(u.getUsername().trim());
        u.setCorreo(u.getCorreo().trim());

        if (u.getNombre().length() > 80
                || u.getUsername().length() > 30
                || u.getCorreo().length() > 100) {

            throw new IllegalArgumentException("usuario.error.datos");
        }
    }

    private void validarPassword(String password) {

        if (password == null || password.isBlank()
                || password.getBytes(StandardCharsets.UTF_8).length > 72) {

            throw new IllegalArgumentException("usuario.error.password");
        }
    }
}