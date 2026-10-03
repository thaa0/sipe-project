package com.demo.sipe.inspecoes.adapter.out.notificacao;

import org.springframework.stereotype.Component;

import com.demo.sipe.compartilhado.domain.exception.ServicoIndisponivelException;
import com.demo.sipe.inspecoes.application.port.out.AvisoNaoRegistradaPort;
import com.demo.sipe.inspecoes.domain.model.InspecaoRecusada;
import com.demo.sipe.inspecoes.domain.model.StatusGeral;
import com.demo.sipe.inspecoes.domain.model.StatusItem;
import com.demo.sipe.notificacao.application.port.in.NotificarInspecaoNaoRegistradaUseCase;
import com.demo.sipe.notificacao.domain.exception.EnvioEmailException;
import com.demo.sipe.notificacao.domain.model.InspecaoNaoRegistrada;

@Component
class AvisoNaoRegistradaAdapter implements AvisoNaoRegistradaPort {

    private final NotificarInspecaoNaoRegistradaUseCase notificar;

    AvisoNaoRegistradaAdapter(NotificarInspecaoNaoRegistradaUseCase notificar) {
        this.notificar = notificar;
    }

    @Override
    public void avisar(InspecaoRecusada recusada) {
        var dados = recusada.dados();
        try {
            notificar.notificar(new InspecaoNaoRegistrada(recusada.motivo().getCodigo(), dados.identificador(),
                    dados.origem().getNome(), recusada.inspetorId(), dados.dataInspecao(), recusada.recebidaEm(),
                    nome(dados.statusGeral()), dados.observacaoGeral(),
                    dados.respostas().stream().map(r -> new InspecaoNaoRegistrada.Item(
                            recusada.descricoes().getOrDefault(r.idItemChecklist(), "(item desconhecido)"),
                            nome(r.status()), r.observacao())).toList(),
                    dados.recargaRealizadaEm(), dados.testeHidrostaticoRealizadoEm(),
                    recusada.foto().map(f -> f.getConteudo()).orElse(null)));
        } catch (EnvioEmailException e) {
            throw new ServicoIndisponivelException("ENVIO_EMAIL_FALHOU",
                    "Não foi possível avisar o Gestor por e-mail agora. A inspeção continua no aparelho e será "
                            + "reenviada.");
        }
    }

    private static String nome(StatusGeral status) {
        return status == StatusGeral.CONFORME ? "Conforme" : "Não conforme";
    }

    private static String nome(StatusItem status) {
        return switch (status) {
            case CONFORME -> "Conforme";
            case NAO_CONFORME -> "Não conforme";
            case NAO_APLICAVEL -> "Não aplicável";
        };
    }
}
