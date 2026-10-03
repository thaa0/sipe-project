package com.demo.sipe.usuarios.adapter.in.web;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.demo.sipe.compartilhado.domain.acesso.Permissao;
import com.demo.sipe.compartilhado.domain.acesso.RequerPermissao;
import com.demo.sipe.compartilhado.domain.acesso.UsuarioAutenticado;
import com.demo.sipe.usuarios.application.port.in.AlterarSituacaoUsuarioUseCase;
import com.demo.sipe.usuarios.application.port.in.AlterarSituacaoUsuarioUseCase.AlterarSituacaoComando;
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
    private final AlterarSituacaoUsuarioUseCase alterarSituacao;

    InspetoresController(CadastrarUsuarioUseCase cadastrarUsuario, ListarUsuariosUseCase listarUsuarios,
            AlterarSituacaoUsuarioUseCase alterarSituacao) {
        this.cadastrarUsuario = cadastrarUsuario;
        this.listarUsuarios = listarUsuarios;
        this.alterarSituacao = alterarSituacao;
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

    @PatchMapping("/{idUsuario}/ativo")
    UsuarioResposta alterarSituacao(@PathVariable UUID idUsuario, @RequestBody AlterarAtivoRequisicao requisicao,
            @AuthenticationPrincipal UsuarioAutenticado usuario) {
        return UsuarioResposta.de(alterarSituacao.alterar(new AlterarSituacaoComando(idUsuario, Perfil.INSPETOR,
                requisicao.ativo(), Solicitantes.de(usuario))));
    }
}
