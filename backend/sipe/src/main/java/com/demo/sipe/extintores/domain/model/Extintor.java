package com.demo.sipe.extintores.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import com.demo.sipe.compartilhado.domain.exception.DetalheErro;
import com.demo.sipe.configuracao.domain.model.TipoAgente;
import com.demo.sipe.extintores.domain.exception.ExtintorJaPosicionadoException;
import com.demo.sipe.extintores.domain.exception.PosicaoInvalidaException;

/**
 * Extintor do campus. O {@code id} (UUID) é o conteúdo do QR; o {@code codExtintor} segue a convenção do campus.
 */
public final class Extintor {

    /** Casas decimais da posição relativa (numeric(9,6) no banco). */
    public static final int ESCALA_POSICAO = 6;

    private final UUID id;
    private final String codExtintor;
    private final TipoAgente tipoAgente;
    private final String capacidade;
    private final LocalDate dataFabricacao;
    private final LocalDate dataUltimaRecarga;
    private final LocalDate dataUltimoTesteHidrostatico;
    private final LocalDate dataUltimaInspecao;
    private final String localizacao;
    private final BigDecimal posicaoX;
    private final BigDecimal posicaoY;
    private final SituacaoExtintor situacao;
    private final boolean ativo;
    private final OffsetDateTime criadoEm;

    private Extintor(UUID id, String codExtintor, TipoAgente tipoAgente, String capacidade, LocalDate dataFabricacao,
            LocalDate dataUltimaRecarga, LocalDate dataUltimoTesteHidrostatico, LocalDate dataUltimaInspecao,
            String localizacao, BigDecimal posicaoX, BigDecimal posicaoY, SituacaoExtintor situacao, boolean ativo,
            OffsetDateTime criadoEm) {
        this.id = Objects.requireNonNull(id);
        this.codExtintor = Objects.requireNonNull(codExtintor);
        this.tipoAgente = Objects.requireNonNull(tipoAgente);
        this.capacidade = Objects.requireNonNull(capacidade);
        this.dataFabricacao = Objects.requireNonNull(dataFabricacao);
        this.dataUltimaRecarga = dataUltimaRecarga;
        this.dataUltimoTesteHidrostatico = dataUltimoTesteHidrostatico;
        this.dataUltimaInspecao = Objects.requireNonNull(dataUltimaInspecao);
        this.localizacao = Objects.requireNonNull(localizacao);
        this.posicaoX = posicaoX;
        this.posicaoY = posicaoY;
        this.situacao = Objects.requireNonNull(situacao);
        this.ativo = ativo;
        this.criadoEm = Objects.requireNonNull(criadoEm);
    }

    /**
     * Novo extintor, ativo, com UUID gerado e situação inicial: vencido se algum vencimento já passou.
     */
    public static Extintor novo(DadosExtintor dados, Vencimentos vencimentos, LocalDate hoje, OffsetDateTime agora) {
        return new Extintor(UUID.randomUUID(), dados.codExtintor(), dados.tipoAgente(), dados.capacidade(),
                dados.dataFabricacao(), dados.dataUltimaRecarga(), dados.dataUltimoTesteHidrostatico(),
                dados.dataUltimaInspecao(), dados.localizacao(), null, null, situacaoPorVencimentos(vencimentos, hoje),
                true, agora);
    }

    /**
     * Mesmo extintor (o UUID do QR não muda) com os dados editados e a situação recalculada. A situação
     * "pendente de recarga" (vinda de ocorrência) não é sobrescrita pela edição.
     */
    public Extintor editado(DadosExtintor dados, Vencimentos vencimentos, LocalDate hoje) {
        SituacaoExtintor novaSituacao = situacao == SituacaoExtintor.PENDENTE_RECARGA ? situacao
                : situacaoPorVencimentos(vencimentos, hoje);
        return new Extintor(id, dados.codExtintor(), dados.tipoAgente(), dados.capacidade(), dados.dataFabricacao(),
                dados.dataUltimaRecarga(), dados.dataUltimoTesteHidrostatico(), dados.dataUltimaInspecao(),
                dados.localizacao(), posicaoX, posicaoY, novaSituacao, ativo, criadoEm);
    }

    /**
     * Extintor após uma inspeção registrada (SIPE-21). Cada data só avança: inspeções sincronizadas fora de ordem
     * (offline) não fazem uma referência voltar no tempo. A situação é recalculada pelos vencimentos; "pendente de
     * recarga" (vinda de ocorrência) só é resolvida quando a inspeção informa a recarga realizada.
     */
    public Extintor inspecionado(EfeitosInspecao efeitos, ParametrosVencimento parametros, LocalDate hoje) {
        LocalDate inspecao = maisRecente(dataUltimaInspecao, efeitos.dataInspecao());
        LocalDate recarga = maisRecente(dataUltimaRecarga, efeitos.recargaRealizadaEm());
        LocalDate teste = maisRecente(dataUltimoTesteHidrostatico, efeitos.testeHidrostaticoRealizadoEm());
        Vencimentos vencimentos = CalculadoraVencimentos.calcular(
                new ReferenciasVencimento(tipoAgente, dataFabricacao, recarga, teste, inspecao), parametros);
        boolean continuaPendente = situacao == SituacaoExtintor.PENDENTE_RECARGA
                && efeitos.recargaRealizadaEm() == null;
        SituacaoExtintor novaSituacao = continuaPendente ? situacao : situacaoPorVencimentos(vencimentos, hoje);
        return new Extintor(id, codExtintor, tipoAgente, capacidade, dataFabricacao, recarga, teste, inspecao,
                localizacao, posicaoX, posicaoY, novaSituacao, ativo, criadoEm);
    }

    private static LocalDate maisRecente(LocalDate atual, LocalDate informada) {
        if (informada == null) {
            return atual;
        }
        return atual == null || informada.isAfter(atual) ? informada : atual;
    }

    /**
     * Posição na planta, relativa à imagem (0 a 1 em cada eixo; 0,0 é o canto superior esquerdo). Substitui a anterior.
     */
    public Extintor posicionado(BigDecimal x, BigDecimal y) {
        List<DetalheErro> problemas = new ArrayList<>();
        validarCoordenada(x, "posicao_x", problemas);
        validarCoordenada(y, "posicao_y", problemas);
        if (!problemas.isEmpty()) {
            throw new PosicaoInvalidaException(problemas);
        }
        return new Extintor(id, codExtintor, tipoAgente, capacidade, dataFabricacao, dataUltimaRecarga,
                dataUltimoTesteHidrostatico, dataUltimaInspecao, localizacao,
                x.setScale(ESCALA_POSICAO, RoundingMode.HALF_UP), y.setScale(ESCALA_POSICAO, RoundingMode.HALF_UP),
                situacao, ativo, criadoEm);
    }

    /**
     * Primeira posição na planta, marcada pelo Inspetor durante a inspeção (SIPE-31). Já posicionado → recusa:
     * corrigir posição é do Gestor ({@link #posicionado(BigDecimal, BigDecimal)}).
     */
    public Extintor posicionadoPelaPrimeiraVez(BigDecimal x, BigDecimal y) {
        if (posicionado()) {
            throw new ExtintorJaPosicionadoException();
        }
        return posicionado(x, y);
    }

    private static void validarCoordenada(BigDecimal valor, String campo, List<DetalheErro> problemas) {
        if (valor == null || valor.signum() < 0 || valor.compareTo(BigDecimal.ONE) > 0) {
            problemas.add(new DetalheErro(campo, "Informe um número entre 0 e 1."));
        }
    }

    public boolean posicionado() {
        return posicaoX != null && posicaoY != null;
    }

    /**
     * Situação atualizada pela passagem do tempo (rotina diária, RF14): vencido se algum vencimento passou; senão em
     * dia. "Pendente de recarga" (vinda de ocorrência) não é sobrescrita.
     */
    public Extintor comSituacaoEm(Vencimentos vencimentos, LocalDate hoje) {
        if (situacao == SituacaoExtintor.PENDENTE_RECARGA) {
            return this;
        }
        SituacaoExtintor nova = situacaoPorVencimentos(vencimentos, hoje);
        return nova == situacao ? this
                : new Extintor(id, codExtintor, tipoAgente, capacidade, dataFabricacao, dataUltimaRecarga,
                        dataUltimoTesteHidrostatico, dataUltimaInspecao, localizacao, posicaoX, posicaoY, nova, ativo,
                        criadoEm);
    }

    /** Após uso emergencial (ocorrência): fica "pendente de recarga" até a recarga ser informada numa inspeção. */
    public Extintor pendenteDeRecarga() {
        return new Extintor(id, codExtintor, tipoAgente, capacidade, dataFabricacao, dataUltimaRecarga,
                dataUltimoTesteHidrostatico, dataUltimaInspecao, localizacao, posicaoX, posicaoY,
                SituacaoExtintor.PENDENTE_RECARGA, ativo, criadoEm);
    }

    /**
     * Extintor fora de uso. Nada é apagado: o histórico de inspeções e ocorrências continua. Não há reativação no MVP.
     */
    public Extintor desativado() {
        return ativo ? new Extintor(id, codExtintor, tipoAgente, capacidade, dataFabricacao, dataUltimaRecarga,
                dataUltimoTesteHidrostatico, dataUltimaInspecao, localizacao, posicaoX, posicaoY, situacao, false,
                criadoEm) : this;
    }

    private static SituacaoExtintor situacaoPorVencimentos(Vencimentos vencimentos, LocalDate hoje) {
        return vencimentos.algumVencidoEm(hoje) ? SituacaoExtintor.VENCIDO : SituacaoExtintor.EM_DIA;
    }

    public static Extintor reconstituir(UUID id, String codExtintor, TipoAgente tipoAgente, String capacidade,
            LocalDate dataFabricacao, LocalDate dataUltimaRecarga, LocalDate dataUltimoTesteHidrostatico,
            LocalDate dataUltimaInspecao, String localizacao, BigDecimal posicaoX, BigDecimal posicaoY,
            SituacaoExtintor situacao, boolean ativo, OffsetDateTime criadoEm) {
        return new Extintor(id, codExtintor, tipoAgente, capacidade, dataFabricacao, dataUltimaRecarga,
                dataUltimoTesteHidrostatico, dataUltimaInspecao, localizacao, posicaoX, posicaoY, situacao, ativo,
                criadoEm);
    }

    public ReferenciasVencimento referencias() {
        return new ReferenciasVencimento(tipoAgente, dataFabricacao, dataUltimaRecarga, dataUltimoTesteHidrostatico,
                dataUltimaInspecao);
    }

    public UUID getId() {
        return id;
    }

    public String getCodExtintor() {
        return codExtintor;
    }

    public TipoAgente getTipoAgente() {
        return tipoAgente;
    }

    public String getCapacidade() {
        return capacidade;
    }

    public LocalDate getDataFabricacao() {
        return dataFabricacao;
    }

    public LocalDate getDataUltimaRecarga() {
        return dataUltimaRecarga;
    }

    public LocalDate getDataUltimoTesteHidrostatico() {
        return dataUltimoTesteHidrostatico;
    }

    public LocalDate getDataUltimaInspecao() {
        return dataUltimaInspecao;
    }

    public String getLocalizacao() {
        return localizacao;
    }

    public BigDecimal getPosicaoX() {
        return posicaoX;
    }

    public BigDecimal getPosicaoY() {
        return posicaoY;
    }

    public SituacaoExtintor getSituacao() {
        return situacao;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public OffsetDateTime getCriadoEm() {
        return criadoEm;
    }
}
