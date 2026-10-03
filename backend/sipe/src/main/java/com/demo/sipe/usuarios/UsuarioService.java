package com.demo.sipe.usuarios;

import java.util.Optional;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public boolean existeAdmin() {
        return usuarioRepository.existsByPerfil(Perfil.ADMIN);
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> buscarPorEmail(String email) {
        return usuarioRepository.findByEmail(Usuario.normalizarEmail(email));
    }

    @Transactional(readOnly = true)
    public Optional<Usuario> buscarPorId(UUID idUsuario) {
        return usuarioRepository.findById(idUsuario);
    }

    /**
     * Cria o primeiro Admin da instância (carga inicial). A senha é gravada somente como hash.
     */
    @Transactional
    public Usuario criarAdminInicial(String nome, String email, String senha) {
        Usuario admin = new Usuario(nome.trim(), email, passwordEncoder.encode(senha), Perfil.ADMIN);
        return usuarioRepository.save(admin);
    }
}
