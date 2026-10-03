package com.demo.sipe.inspecoes.domain.model;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.compartilhado.domain.foto.FotoJpeg;
import com.demo.sipe.inspecoes.domain.exception.ChecklistIncompletoException;
import com.demo.sipe.inspecoes.domain.exception.ChecklistVazioException;
import com.demo.sipe.inspecoes.domain.exception.DadosInspecaoInvalidosException;
import com.demo.sipe.inspecoes.domain.exception.ItemDesconhecidoException;

/**
 * Inspeção de um extintor. Imutável (Fonte §3.2): cada inspeção é um registro novo, sem edição nem exclusão.
 */
public final class Inspecao {

    private final UUID id;
    private final UUID extintorId;
    private final UUID inspetorId;
    private final OffsetDateTime dataInspecao;
    private final StatusGeral statusGeral;
    private final String observacaoGeral;
    private final FotoJpeg foto;
    private final LocalDate recargaRealizadaEm;
    private final LocalDate testeHidrostaticoRealizadoEm;
    private final OffsetDateTime criadoEm;
    private final List<ItemInspecionado> itens;

    private Inspecao(UUID id, UUID extintorId, UUID inspetorId, OffsetDateTime dataInspecao, StatusGeral statusGeral,
            String observacaoGeral, FotoJpeg foto, LocalDate recargaRealizadaEm,
            LocalDate testeHidrostaticoRealizadoEm, OffsetDateTime criadoEm, List<ItemInspecionado> itens) {
        this.id = Objects.requireNonNull(id);
        this.extintorId = Objects.requireNonNull(extintorId);
        this.inspetorId = Objects.requireNonNull(inspetorId);
        this.dataInspecao = Objects.requireNonNull(dataInspecao);
        this.statusGeral = Objects.requireNonNull(statusGeral);
        this.observacaoGeral = observacaoGeral;
        this.foto = foto;
        this.recargaRealizadaEm = recargaRealizadaEm;
        this.testeHidrostaticoRealizadoEm = testeHidrostaticoRealizadoEm;
        this.criadoEm = Objects.requireNonNull(criadoEm);
        this.itens = List.copyOf(itens);
    }

    /**
     * Nova inspeção online (SIPE-21): as respostas devem cobrir exatamente os itens ativos do checklist. Cada item
     * guarda o texto vigente; o status geral é calculado aqui; o id é gerado no servidor.
     */
    public static Inspecao registrar(DadosInspecao dados, List<ItemDoChecklist> checklistAtivo, UUID inspetorId,
            Optional<FotoJpeg> foto, OffsetDateTime agora) {
        if (checklistAtivo.isEmpty()) {
            throw new ChecklistVazioException();
        }
        Map<UUID, ItemDoChecklist> ativos = checklistAtivo.stream()
                .collect(Collectors.toMap(ItemDoChecklist::idItemChecklist, Function.identity()));
        conferirDesconhecidos(dados.respostas(), ativos);
        conferirFaltantes(dados.respostas(), checklistAtivo);
        List<ItemInspecionado> itens = dados.respostas().stream()
                .sorted((a, b) -> Integer.compare(ativos.get(a.idItemChecklist()).ordem(),
                        ativos.get(b.idItemChecklist()).ordem()))
                .map(r -> new ItemInspecionado(UUID.randomUUID(), r.idItemChecklist(),
                        ativos.get(r.idItemChecklist()).descricao(), r.status(), r.observacao()))
                .toList();
        return new Inspecao(UUID.randomUUID(), dados.extintorId(), inspetorId, dados.dataInspecao(),
                StatusGeral.de(itens.stream().map(ItemInspecionado::status).toList()), dados.observacaoGeral(),
                foto.orElse(null), dados.recargaRealizadaEm(), dados.testeHidrostaticoRealizadoEm(), agora, itens);
    }

    /**
     * Inspeção vinda da sincronização offline (SIPE-24). Não exige cobrir os itens ativos (o checklist pode ter
     * mudado enquanto o aparelho estava offline), mas cada item precisa existir; o texto gravado é o vigente agora.
     *
     * @param descricoes texto atual de todos os itens do checklist, ativos ou não
     */
    public static Inspecao sincronizada(DadosSincronizacao dados, UUID extintorId, Map<UUID, String> descricoes,
            UUID inspetorId, Optional<FotoJpeg> foto, OffsetDateTime agora) {
        List<DetalheErro> desconhecidos = new ArrayList<>();
        for (int i = 0; i < dados.respostas().size(); i++) {
            if (!descricoes.containsKey(dados.respostas().get(i).idItemChecklist())) {
                desconhecidos.add(new DetalheErro("respostas[" + i + "].item_checklist_id", "Item inexistente."));
            }
        }
        if (!desconhecidos.isEmpty()) {
            throw new ItemDesconhecidoException(desconhecidos);
        }
        List<ItemInspecionado> itens = dados.respostas().stream()
                .map(r -> new ItemInspecionado(UUID.randomUUID(), r.idItemChecklist(),
                        descricoes.get(r.idItemChecklist()), r.status(), r.observacao()))
                .toList();
        return new Inspecao(UUID.randomUUID(), extintorId, inspetorId, dados.dataInspecao(), dados.statusGeral(),
                dados.observacaoGeral(), foto.orElse(null), dados.recargaRealizadaEm(),
                dados.testeHidrostaticoRealizadoEm(), agora, itens);
    }

    public static Inspecao reconstituir(UUID id, UUID extintorId, UUID inspetorId, OffsetDateTime dataInspecao,
            StatusGeral statusGeral, String observacaoGeral, FotoJpeg foto, LocalDate recargaRealizadaEm,
            LocalDate testeHidrostaticoRealizadoEm, OffsetDateTime criadoEm, List<ItemInspecionado> itens) {
        return new Inspecao(id, extintorId, inspetorId, dataInspecao, statusGeral, observacaoGeral, foto,
                recargaRealizadaEm, testeHidrostaticoRealizadoEm, criadoEm, itens);
    }

    /** Datas que a inspeção leva ao extintor; a data da inspeção é o dia no fuso do campus. */
    public EfeitosNoExtintor efeitosNoExtintor(ZoneId fusoCampus) {
        return new EfeitosNoExtintor(dataInspecao.atZoneSameInstant(fusoCampus).toLocalDate(), recargaRealizadaEm,
                testeHidrostaticoRealizadoEm);
    }

    /** A mesma inspeção com os itens em outra ordem de exibição (ex.: a ordem atual do checklist). */
    public Inspecao comItensOrdenados(Comparator<ItemInspecionado> ordem) {
        return new Inspecao(id, extintorId, inspetorId, dataInspecao, statusGeral, observacaoGeral, foto,
                recargaRealizadaEm, testeHidrostaticoRealizadoEm, criadoEm, itens.stream().sorted(ordem).toList());
    }

    private static void conferirDesconhecidos(List<RespostaItem> respostas, Map<UUID, ItemDoChecklist> ativos) {
        List<DetalheErro> problemas = new ArrayList<>();
        for (int i = 0; i < respostas.size(); i++) {
            if (!ativos.containsKey(respostas.get(i).idItemChecklist())) {
                problemas.add(new DetalheErro("itens[" + i + "].item_checklist_id",
                        "Item inexistente ou desativado no checklist. Recarregue o formulário."));
            }
        }
        if (!problemas.isEmpty()) {
            throw new DadosInspecaoInvalidosException(problemas);
        }
    }

    private static void conferirFaltantes(List<RespostaItem> respostas, List<ItemDoChecklist> checklistAtivo) {
        var respondidos = respostas.stream().map(RespostaItem::idItemChecklist).collect(Collectors.toSet());
        List<DetalheErro> faltantes = checklistAtivo.stream()
                .filter(item -> !respondidos.contains(item.idItemChecklist()))
                .map(item -> new DetalheErro("itens", "Responda o item: " + item.descricao()))
                .toList();
        if (!faltantes.isEmpty()) {
            throw new ChecklistIncompletoException(faltantes);
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getExtintorId() {
        return extintorId;
    }

    public UUID getInspetorId() {
        return inspetorId;
    }

    public OffsetDateTime getDataInspecao() {
        return dataInspecao;
    }

    public StatusGeral getStatusGeral() {
        return statusGeral;
    }

    public String getObservacaoGeral() {
        return observacaoGeral;
    }

    public Optional<FotoJpeg> getFoto() {
        return Optional.ofNullable(foto);
    }

    public LocalDate getRecargaRealizadaEm() {
        return recargaRealizadaEm;
    }

    public LocalDate getTesteHidrostaticoRealizadoEm() {
        return testeHidrostaticoRealizadoEm;
    }

    public OffsetDateTime getCriadoEm() {
        return criadoEm;
    }

    public List<ItemInspecionado> getItens() {
        return itens;
    }
}
