package com.demo.sipe.configuracao.adapter.out.ambiente;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

import com.demo.sipe.configuracao.application.exception.CargaInicialException;
import com.demo.sipe.configuracao.application.port.out.DadosAdminInicial;
import com.demo.sipe.configuracao.application.port.out.DadosConfiguracaoInicial;
import com.demo.sipe.configuracao.application.port.out.FonteCargaInicialPort;
import com.demo.sipe.configuracao.domain.model.Configuracao;

/**
 * Lê e valida as variáveis de ambiente da carga inicial, acumulando todos os problemas numa única falha.
 */
@Component
class FonteCargaInicialAmbienteAdapter implements FonteCargaInicialPort {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final CargaInicialProperties propriedades;

    FonteCargaInicialAmbienteAdapter(CargaInicialProperties propriedades) {
        this.propriedades = propriedades;
    }

    @Override
    public ValoresCargaInicial ler(boolean precisaAdmin, boolean precisaConfiguracao) {
        List<String> problemas = new ArrayList<>();
        DadosAdminInicial admin = precisaAdmin ? lerAdmin(problemas) : null;
        DadosConfiguracaoInicial configuracao = precisaConfiguracao ? lerConfiguracao(problemas) : null;
        if (!problemas.isEmpty()) {
            throw new CargaInicialException(problemas);
        }
        return new ValoresCargaInicial(admin, configuracao);
    }

    private DadosAdminInicial lerAdmin(List<String> problemas) {
        String nome = exigirTexto(propriedades.adminNome(), "SIPE_ADMIN_NOME", problemas);
        String senha = exigirTexto(propriedades.adminSenha(), "SIPE_ADMIN_SENHA", problemas);
        String email = exigirTexto(propriedades.adminEmail(), "SIPE_ADMIN_EMAIL", problemas);
        if (email != null && !EMAIL.matcher(email.trim()).matches()) {
            problemas.add("SIPE_ADMIN_EMAIL não é um e-mail válido");
        }
        return new DadosAdminInicial(nome, email, senha);
    }

    private DadosConfiguracaoInicial lerConfiguracao(List<String> problemas) {
        Integer frequencia = exigirInteiro(propriedades.frequenciaInspecaoDias(), "SIPE_FREQUENCIA_INSPECAO_DIAS",
                Configuracao.FREQUENCIA_MINIMA_DIAS, problemas);
        Integer antecedencia = exigirInteiro(propriedades.diasAntecedenciaAlerta(), "SIPE_DIAS_ANTECEDENCIA_ALERTA",
                Configuracao.ANTECEDENCIA_MINIMA_DIAS, problemas);
        return frequencia == null || antecedencia == null ? null
                : new DadosConfiguracaoInicial(frequencia, antecedencia);
    }

    private static String exigirTexto(String valor, String variavel, List<String> problemas) {
        if (valor == null || valor.isBlank()) {
            problemas.add(variavel + " não definida");
            return null;
        }
        return valor;
    }

    private static Integer exigirInteiro(String valor, String variavel, int minimo, List<String> problemas) {
        if (exigirTexto(valor, variavel, problemas) == null) {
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
