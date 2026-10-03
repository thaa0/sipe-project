package com.demo.sipe.inspecoes.application.service;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.compartilhado.domain.foto.FotoJpeg;
import com.demo.sipe.inspecoes.application.port.in.SincronizarInspecaoUseCase;
import com.demo.sipe.inspecoes.application.port.out.AvisoNaoRegistradaPort;
import com.demo.sipe.inspecoes.application.port.out.ChecklistInspecaoPort;
import com.demo.sipe.inspecoes.application.port.out.ExtintoresInspecaoPort;
import com.demo.sipe.inspecoes.application.port.out.ExtintoresInspecaoPort.ExtintorCadastrado;
import com.demo.sipe.inspecoes.application.port.out.InspecaoRepositoryPort;
import com.demo.sipe.inspecoes.domain.model.DadosBrutosSincronizacao;
import com.demo.sipe.inspecoes.domain.model.DadosSincronizacao;
import com.demo.sipe.inspecoes.domain.model.Inspecao;
import com.demo.sipe.inspecoes.domain.model.InspecaoRecusada;
import com.demo.sipe.inspecoes.domain.model.MotivoNaoRegistrada;
import com.demo.sipe.inspecoes.domain.model.RegrasRegistroInspecao;
import com.demo.sipe.inspecoes.domain.model.ResultadoSincronizacao;

public class SincronizarInspecaoService implements SincronizarInspecaoUseCase {

    private final ExtintoresInspecaoPort extintores;
    private final ChecklistInspecaoPort checklist;
    private final InspecaoRepositoryPort inspecoes;
    private final AvisoNaoRegistradaPort aviso;
    private final Clock relogio;
    private final ZoneId fusoHorario;

    public SincronizarInspecaoService(ExtintoresInspecaoPort extintores, ChecklistInspecaoPort checklist,
            InspecaoRepositoryPort inspecoes, AvisoNaoRegistradaPort aviso, Clock relogio, ZoneId fusoHorario) {
        this.extintores = extintores;
        this.checklist = checklist;
        this.inspecoes = inspecoes;
        this.aviso = aviso;
        this.relogio = relogio;
        this.fusoHorario = fusoHorario;
    }

    @Override
    @Transactional
    public ResultadoSincronizacao sincronizar(UUID idInspetor, DadosBrutosSincronizacao brutos, byte[] conteudoFoto) {
        DadosSincronizacao dados = RegrasRegistroInspecao.converterSincronizacao(brutos);
        Optional<FotoJpeg> foto = FotoJpeg.opcional(conteudoFoto);
        Map<UUID, String> descricoes = checklist.descricaoDeTodosOsItens();
        OffsetDateTime agora = OffsetDateTime.now(relogio);

        Optional<ExtintorCadastrado> extintor = extintores.localizar(dados.origem(), dados.identificador());
        if (extintor.isEmpty() || !extintor.get().ativo()) {
            MotivoNaoRegistrada motivo = extintor.isEmpty() ? MotivoNaoRegistrada.INEXISTENTE
                    : MotivoNaoRegistrada.DESATIVADO;
            aviso.avisar(new InspecaoRecusada(dados, motivo, idInspetor, agora, foto, descricoes));
            return ResultadoSincronizacao.naoRegistrada(motivo);
        }

        Inspecao inspecao = Inspecao.sincronizada(dados, extintor.get().id(), descricoes, idInspetor, foto, agora);
        inspecoes.salvar(inspecao);
        extintores.aplicarInspecao(inspecao.getExtintorId(), inspecao.efeitosNoExtintor(fusoHorario));
        return ResultadoSincronizacao.registrada(inspecao.getId());
    }
}
