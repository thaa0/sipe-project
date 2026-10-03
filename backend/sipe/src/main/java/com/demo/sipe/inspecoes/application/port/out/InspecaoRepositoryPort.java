package com.demo.sipe.inspecoes.application.port.out;

import java.util.Optional;
import java.util.UUID;

import com.demo.sipe.compartilhado.domain.foto.FotoJpeg;
import com.demo.sipe.compartilhado.domain.paginacao.Pagina;
import com.demo.sipe.compartilhado.domain.paginacao.Paginacao;
import com.demo.sipe.inspecoes.domain.model.Inspecao;
import com.demo.sipe.inspecoes.domain.model.ResumoInspecao;

public interface InspecaoRepositoryPort {

    /** Grava a inspeção com seus itens. Só inserção: inspeções são imutáveis. */
    void salvar(Inspecao inspecao);

    /** Resumos sem o nome do inspetor, da mais recente para a mais antiga. Não carrega fotos. */
    Pagina<ResumoInspecao> listarDoExtintor(UUID idExtintor, Paginacao paginacao);

    Optional<Inspecao> buscarPorId(UUID idInspecao);

    /** Vazio se a inspeção não existir ou não tiver foto. */
    Optional<FotoJpeg> fotoDe(UUID idInspecao);
}
