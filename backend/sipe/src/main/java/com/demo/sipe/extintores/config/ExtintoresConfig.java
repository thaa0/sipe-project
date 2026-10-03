package com.demo.sipe.extintores.config;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.demo.sipe.extintores.application.port.in.AcompanharVencimentosUseCase;
import com.demo.sipe.extintores.application.port.in.AplicarInspecaoNoExtintorUseCase;
import com.demo.sipe.extintores.application.port.in.CadastrarExtintorUseCase;
import com.demo.sipe.extintores.application.port.in.ConsultarExtintorUseCase;
import com.demo.sipe.extintores.application.port.in.DesativarExtintorUseCase;
import com.demo.sipe.extintores.application.port.in.EditarExtintorUseCase;
import com.demo.sipe.extintores.application.port.in.ImportarExtintoresUseCase;
import com.demo.sipe.extintores.application.port.in.ListarExtintoresNaPlantaUseCase;
import com.demo.sipe.extintores.application.port.in.ListarExtintoresUseCase;
import com.demo.sipe.extintores.application.port.in.MarcarPendenteRecargaUseCase;
import com.demo.sipe.extintores.application.port.in.MarcarPrimeiraPosicaoUseCase;
import com.demo.sipe.extintores.application.port.in.PosicionarExtintorUseCase;
import com.demo.sipe.extintores.application.port.out.ExtintorRepositoryPort;
import com.demo.sipe.extintores.application.port.out.LeitorPlanilhaPort;
import com.demo.sipe.extintores.application.port.out.ParametrosVencimentoPort;
import com.demo.sipe.extintores.application.port.out.PlantaBaixaPort;
import com.demo.sipe.extintores.application.service.AcompanharVencimentosService;
import com.demo.sipe.extintores.application.service.AplicarInspecaoNoExtintorService;
import com.demo.sipe.extintores.application.service.CadastrarExtintorService;
import com.demo.sipe.extintores.application.service.ConsultarExtintorService;
import com.demo.sipe.extintores.application.service.DesativarExtintorService;
import com.demo.sipe.extintores.application.service.EditarExtintorService;
import com.demo.sipe.extintores.application.service.ImportarExtintoresService;
import com.demo.sipe.extintores.application.service.ListarExtintoresNaPlantaService;
import com.demo.sipe.extintores.application.service.ListarExtintoresService;
import com.demo.sipe.extintores.application.service.MarcarPendenteRecargaService;
import com.demo.sipe.extintores.application.service.MarcarPrimeiraPosicaoService;
import com.demo.sipe.extintores.application.service.PosicionarExtintorService;

/**
 * Configuração do módulo extintores: liga os casos de uso (ports de entrada) às implementações.
 */
@Configuration(proxyBeanMethods = false)
public class ExtintoresConfig {

    @Bean
    CadastrarExtintorUseCase cadastrarExtintorUseCase(ExtintorRepositoryPort extintores,
            ParametrosVencimentoPort parametros, Clock relogio, ZoneId fusoHorario) {
        return new CadastrarExtintorService(extintores, parametros, relogio, fusoHorario);
    }

    @Bean
    ConsultarExtintorUseCase consultarExtintorUseCase(ExtintorRepositoryPort extintores,
            ParametrosVencimentoPort parametros) {
        return new ConsultarExtintorService(extintores, parametros);
    }

    @Bean
    ImportarExtintoresUseCase importarExtintoresUseCase(LeitorPlanilhaPort leitor, ExtintorRepositoryPort extintores,
            ParametrosVencimentoPort parametros, Clock relogio, ZoneId fusoHorario) {
        return new ImportarExtintoresService(leitor, extintores, parametros, relogio, fusoHorario);
    }

    @Bean
    EditarExtintorUseCase editarExtintorUseCase(ExtintorRepositoryPort extintores, ParametrosVencimentoPort parametros,
            Clock relogio, ZoneId fusoHorario) {
        return new EditarExtintorService(extintores, parametros, relogio, fusoHorario);
    }

    @Bean
    DesativarExtintorUseCase desativarExtintorUseCase(ExtintorRepositoryPort extintores,
            ParametrosVencimentoPort parametros) {
        return new DesativarExtintorService(extintores, parametros);
    }

    @Bean
    ListarExtintoresUseCase listarExtintoresUseCase(ExtintorRepositoryPort extintores,
            ParametrosVencimentoPort parametros) {
        return new ListarExtintoresService(extintores, parametros);
    }

    @Bean
    PosicionarExtintorUseCase posicionarExtintorUseCase(ExtintorRepositoryPort extintores, PlantaBaixaPort planta,
            ParametrosVencimentoPort parametros) {
        return new PosicionarExtintorService(extintores, planta, parametros);
    }

    @Bean
    ListarExtintoresNaPlantaUseCase listarExtintoresNaPlantaUseCase(ExtintorRepositoryPort extintores) {
        return new ListarExtintoresNaPlantaService(extintores);
    }

    @Bean
    AplicarInspecaoNoExtintorUseCase aplicarInspecaoNoExtintorUseCase(ExtintorRepositoryPort extintores,
            ParametrosVencimentoPort parametros, Clock relogio, ZoneId fusoHorario) {
        return new AplicarInspecaoNoExtintorService(extintores, parametros, relogio, fusoHorario);
    }

    @Bean
    MarcarPendenteRecargaUseCase marcarPendenteRecargaUseCase(ExtintorRepositoryPort extintores) {
        return new MarcarPendenteRecargaService(extintores);
    }

    @Bean
    AcompanharVencimentosUseCase acompanharVencimentosUseCase(ExtintorRepositoryPort extintores,
            ParametrosVencimentoPort parametros, Clock relogio, ZoneId fusoHorario) {
        return new AcompanharVencimentosService(extintores, parametros, relogio, fusoHorario);
    }

    @Bean
    MarcarPrimeiraPosicaoUseCase marcarPrimeiraPosicaoUseCase(ExtintorRepositoryPort extintores, PlantaBaixaPort planta) {
        return new MarcarPrimeiraPosicaoService(extintores, planta);
    }
}
