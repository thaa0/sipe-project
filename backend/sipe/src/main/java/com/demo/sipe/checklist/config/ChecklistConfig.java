package com.demo.sipe.checklist.config;

import java.time.Clock;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.demo.sipe.checklist.application.port.in.AlterarSituacaoItemChecklistUseCase;
import com.demo.sipe.checklist.application.port.in.CadastrarItemChecklistUseCase;
import com.demo.sipe.checklist.application.port.in.EditarItemChecklistUseCase;
import com.demo.sipe.checklist.application.port.in.ListarItensChecklistUseCase;
import com.demo.sipe.checklist.application.port.in.ReordenarChecklistUseCase;
import com.demo.sipe.checklist.application.port.out.ItemChecklistRepositoryPort;
import com.demo.sipe.checklist.application.service.AlterarSituacaoItemChecklistService;
import com.demo.sipe.checklist.application.service.CadastrarItemChecklistService;
import com.demo.sipe.checklist.application.service.EditarItemChecklistService;
import com.demo.sipe.checklist.application.service.ListarItensChecklistService;
import com.demo.sipe.checklist.application.service.ReordenarChecklistService;
import com.demo.sipe.checklist.domain.model.RegrasDescricaoItem;

/**
 * Configuração do módulo checklist: liga os casos de uso (ports de entrada) às implementações.
 */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(ChecklistProperties.class)
public class ChecklistConfig {

    @Bean
    RegrasDescricaoItem regrasDescricaoItem(ChecklistProperties propriedades) {
        return new RegrasDescricaoItem(propriedades.descricaoTamanhoMaximo());
    }

    @Bean
    ListarItensChecklistUseCase listarItensChecklistUseCase(ItemChecklistRepositoryPort itens) {
        return new ListarItensChecklistService(itens);
    }

    @Bean
    CadastrarItemChecklistUseCase cadastrarItemChecklistUseCase(ItemChecklistRepositoryPort itens,
            RegrasDescricaoItem regras, Clock relogio) {
        return new CadastrarItemChecklistService(itens, regras, relogio);
    }

    @Bean
    EditarItemChecklistUseCase editarItemChecklistUseCase(ItemChecklistRepositoryPort itens,
            RegrasDescricaoItem regras) {
        return new EditarItemChecklistService(itens, regras);
    }

    @Bean
    ReordenarChecklistUseCase reordenarChecklistUseCase(ItemChecklistRepositoryPort itens) {
        return new ReordenarChecklistService(itens);
    }

    @Bean
    AlterarSituacaoItemChecklistUseCase alterarSituacaoItemChecklistUseCase(ItemChecklistRepositoryPort itens) {
        return new AlterarSituacaoItemChecklistService(itens);
    }
}
