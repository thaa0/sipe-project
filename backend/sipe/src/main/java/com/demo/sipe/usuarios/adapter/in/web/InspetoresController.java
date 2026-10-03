package com.demo.sipe.usuarios.adapter.in.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.demo.sipe.compartilhado.domain.acesso.Permissao;
import com.demo.sipe.compartilhado.domain.acesso.RequerPermissao;
import com.demo.sipe.compartilhado.domain.acesso.UsuarioAutenticado;
import com.demo.sipe.usuarios.application.port.in.CadastrarUsuarioUseCase;
import com.demo.sipe.usuarios.application.port.in.CadastrarUsuarioUseCase.NovoUsuarioComando;
import com.demo.sipe.usuarios.application.port.in.ListarUsuariosUseCase;
import com.demo.sipe.compartilhado.domain.acesso.Perfil;

@RestController
@RequestMapping("/api/v1/inspetores")
@RequerPermissao(Permissao.GERENCIAR_INSPETORES)
class InspetoresController {

    private final CadastrarUsuarioUseCase cadastrarUsuario;
    private final ListarUsuariosUseCase listarUsuarios;

    InspetoresController(CadastrarUsuarioUseCase cadastrarUsuario, ListarUsuariosUseCase listarUsuarios) {
        this.cadastrarUsuario = cadastrarUsuario;
        this.listarUsuarios = listarUsuarios;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    UsuarioResposta cadastrar(@RequestBody NovoUsuarioRequisicao requisicao,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return UsuarioResposta.de(cadastrarUsuario.cadastrar(new NovoUsuarioComando(requisicao.nome(),
                requisicao.email(), requisicao.senha(), Perfil.INSPETOR, Solicitantes.de(usuario))));
    }

    @GetMapping
    List<UsuarioResposta> listar(@AuthenticationPrincipal UsuarioAutenticado usuario) {
        return listarUsuarios.listar(Perfil.INSPETOR, Solicitantes.de(usuario)).stream()
                .map(UsuarioResposta::de).toList();
    }
}
