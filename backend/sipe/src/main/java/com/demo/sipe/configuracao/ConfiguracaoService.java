package com.demo.sipe.configuracao;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.demo.sipe.compartilhado.erro.ApiException;
import com.demo.sipe.compartilhado.erro.DetalheErro;

@Service
public class ConfiguracaoService {

    private final ConfiguracaoRepository configuracaoRepository;

    public ConfiguracaoService(ConfiguracaoRepository configuracaoRepository) {
        this.configuracaoRepository = configuracaoRepository;
    }

    @Transactional(readOnly = true)
    public boolean existe() {
        return configuracaoRepository.existsById(Configuracao.ID_UNICO);
    }

    @Transactional
    public Configuracao criarInicial(int frequenciaInspecaoDias, int diasAntecedenciaAlerta) {
        return configuracaoRepository.save(new Configuracao(frequenciaInspecaoDias, diasAntecedenciaAlerta));
    }

    @Transactional(readOnly = true)
    public Configuracao obter() {
        return configuracaoRepository.findById(Configuracao.ID_UNICO)
                .orElseThrow(() -> new IllegalStateException("Configuração da instância não encontrada."));
    }

    @Transactional
    public Configuracao atualizarFrequenciaInspecao(Integer frequenciaInspecaoDias) {
        if (frequenciaInspecaoDias == null || frequenciaInspecaoDias < 1) {
            throw new ApiException(HttpStatus.UNPROCESSABLE_CONTENT, "CONFIG_INVALIDA",
                    "O intervalo de inspeção deve ser um número inteiro maior ou igual a 1.",
                    List.of(new DetalheErro("frequencia_inspecao_dias", "deve ser maior ou igual a 1")));
        }
        Configuracao configuracao = obter();
        configuracao.alterarFrequenciaInspecao(frequenciaInspecaoDias);
        return configuracaoRepository.save(configuracao);
    }
}
