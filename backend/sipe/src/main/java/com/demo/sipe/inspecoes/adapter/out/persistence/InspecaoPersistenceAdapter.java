package com.demo.sipe.inspecoes.adapter.out.persistence;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Component;

import com.demo.sipe.compartilhado.domain.foto.FotoJpeg;
import com.demo.sipe.compartilhado.domain.paginacao.Pagina;
import com.demo.sipe.compartilhado.domain.paginacao.Paginacao;
import com.demo.sipe.inspecoes.application.port.out.InspecaoRepositoryPort;
import com.demo.sipe.inspecoes.domain.model.Inspecao;
import com.demo.sipe.inspecoes.domain.model.ResumoInspecao;
import com.demo.sipe.inspecoes.domain.model.StatusGeral;

@Component
class InspecaoPersistenceAdapter implements InspecaoRepositoryPort {

    private final InspecaoJpaRepository jpaRepository;

    InspecaoPersistenceAdapter(InspecaoJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public void salvar(Inspecao inspecao) {
        jpaRepository.saveAndFlush(InspecaoJpaEntity.de(inspecao));
    }

    @Override
    public Pagina<ResumoInspecao> listarDoExtintor(UUID idExtintor, Paginacao paginacao) {
        Page<LinhaResumoInspecao> pagina = jpaRepository.resumosDoExtintor(idExtintor,
                PageRequest.of(paginacao.numero() - 1, paginacao.tamanho()));
        return new Pagina<>(pagina.getContent().stream()
                .map(l -> new ResumoInspecao(l.id(), l.dataInspecao(), l.inspetorId(), null,
                        StatusGeral.deCodigo(l.statusGeral())
                                .orElseThrow(() -> new IllegalStateException("Status geral: " + l.statusGeral()))))
                .toList(), paginacao.numero(), paginacao.tamanho(), pagina.getTotalElements());
    }

    @Override
    public Optional<Inspecao> buscarPorId(UUID idInspecao) {
        return jpaRepository.findById(idInspecao).map(InspecaoJpaEntity::paraDominio);
    }

    @Override
    public Optional<FotoJpeg> fotoDe(UUID idInspecao) {
        return jpaRepository.fotoDe(idInspecao).map(FotoJpeg::reconstituir);
    }
}
