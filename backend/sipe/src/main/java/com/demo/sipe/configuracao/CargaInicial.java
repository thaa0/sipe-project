package com.demo.sipe.configuracao;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.demo.sipe.usuarios.UsuarioService;

/**
 * Carga inicial idempotente: cria o primeiro Admin e a configuração da instância se ainda não existirem.
 * As variáveis só são exigidas para o que ainda precisa ser criado.
 */
@Component
public class CargaInicial implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(CargaInicial.class);

    private final CargaInicialProperties propriedades;
    private final UsuarioService usuarioService;
    private final ConfiguracaoService configuracaoService;

    public CargaInicial(CargaInicialProperties propriedades, UsuarioService usuarioService,
            ConfiguracaoService configuracaoService) {
        this.propriedades = propriedades;
        this.usuarioService = usuarioService;
        this.configuracaoService = configuracaoService;
    }

    @Override
    public void run(ApplicationArguments args) {
        executar();
    }

    public void executar() {
        boolean criarAdmin = !usuarioService.existeAdmin();
        boolean criarConfiguracao = !configuracaoService.existe();
        if (!criarAdmin && !criarConfiguracao) {
            log.debug("Carga inicial: Admin e configuração já existem; nada a fazer.");
            return;
        }

        List<String> problemas = new ArrayList<>();
        if (criarAdmin) {
            exigirTexto(propriedades.adminNome(), "SIPE_ADMIN_NOME", problemas);
            exigirTexto(propriedades.adminSenha(), "SIPE_ADMIN_SENHA", problemas);
            if (exigirTexto(propriedades.adminEmail(), "SIPE_ADMIN_EMAIL", problemas)
                    && !propriedades.adminEmail().matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
                problemas.add("SIPE_ADMIN_EMAIL não é um e-mail válido");
            }
        }
        Integer frequencia = null;
        Integer antecedencia = null;
        if (criarConfiguracao) {
            frequencia = exigirInteiro(propriedades.frequenciaInspecaoDias(), "SIPE_FREQUENCIA_INSPECAO_DIAS", 1,
                    problemas);
            antecedencia = exigirInteiro(propriedades.diasAntecedenciaAlerta(), "SIPE_DIAS_ANTECEDENCIA_ALERTA", 0,
                    problemas);
        }
        if (!problemas.isEmpty()) {
            throw new CargaInicialException(problemas);
        }

        if (criarAdmin) {
            usuarioService.criarAdminInicial(propriedades.adminNome(), propriedades.adminEmail(),
                    propriedades.adminSenha());
            log.info("Carga inicial: Admin inicial criado.");
        }
        if (criarConfiguracao) {
            configuracaoService.criarInicial(frequencia, antecedencia);
            log.info("Carga inicial: configuração da instância criada.");
        }
    }

    private static boolean exigirTexto(String valor, String variavel, List<String> problemas) {
        if (valor == null || valor.isBlank()) {
            problemas.add(variavel + " não definida");
            return false;
        }
        return true;
    }

    private static Integer exigirInteiro(String valor, String variavel, int minimo, List<String> problemas) {
        if (!exigirTexto(valor, variavel, problemas)) {
            return null;
        }
        try {
            int numero = Integer.parseInt(valor.trim());
            if (numero < minimo) {
                problemas.add(variavel + " deve ser maior ou igual a " + minimo);
                return null;
            }
            return numero;
        } catch (NumberFormatException e) {
            problemas.add(variavel + " deve ser um número inteiro");
            return null;
        }
    }
}
