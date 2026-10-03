package com.demo.sipe.autenticacao;

import java.util.Optional;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.autenticacao.AutenticacaoDtos.LoginResposta;
import com.demo.sipe.autenticacao.AutenticacaoDtos.TokensResposta;
import com.demo.sipe.autenticacao.AutenticacaoDtos.UsuarioResumo;
import com.demo.sipe.compartilhado.erro.ApiException;
import com.demo.sipe.usuarios.Usuario;
import com.demo.sipe.usuarios.UsuarioService;

@Service
public class AutenticacaoService {

    private final UsuarioService usuarioService;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    // Comparado quando o e-mail não existe, para o tempo de resposta não revelar se o e-mail está cadastrado.
    private final String hashFicticio;

    public AutenticacaoService(UsuarioService usuarioService, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.usuarioService = usuarioService;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.hashFicticio = passwordEncoder.encode(UUID.randomUUID().toString());
    }

    @Transactional(readOnly = true)
    public LoginResposta login(String email, String senha) {
        Optional<Usuario> encontrado = usuarioService.buscarPorEmail(email);
        boolean senhaConfere = passwordEncoder.matches(senha,
                encontrado.map(Usuario::getSenhaHash).orElse(hashFicticio));
        Usuario usuario = encontrado
                .filter(u -> senhaConfere && u.isAtivo())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "CREDENCIAIS_INVALIDAS",
                        "Credenciais inválidas."));
        return new LoginResposta(jwtService.gerarAccessToken(usuario), jwtService.gerarRefreshToken(usuario),
                UsuarioResumo.de(usuario));
    }

    @Transactional(readOnly = true)
    public TokensResposta renovar(String refreshToken) {
        UUID idUsuario = jwtService.validarRefreshToken(refreshToken);
        Usuario usuario = usuarioAtivo(idUsuario);
        return new TokensResposta(jwtService.gerarAccessToken(usuario), jwtService.gerarRefreshToken(usuario));
    }

    @Transactional(readOnly = true)
    public Usuario usuarioAtivo(UUID idUsuario) {
        return usuarioService.buscarPorId(idUsuario)
                .filter(Usuario::isAtivo)
                .orElseThrow(TokenInvalidoException::new);
    }
}
