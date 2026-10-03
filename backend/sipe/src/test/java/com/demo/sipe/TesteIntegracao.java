package com.demo.sipe;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;

/**
 * Teste de integração com PostgreSQL (Testcontainers), MockMvc e as variáveis da carga inicial definidas.
 * Todas as classes anotadas compartilham o mesmo contexto Spring.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
@TestPropertySource(properties = {
		"SIPE_ADMIN_NOME=Admin Teste",
		"SIPE_ADMIN_EMAIL=Admin@Teste.IFBA.edu.br",
		"SIPE_ADMIN_SENHA=senha-teste-123",
		"SIPE_FREQUENCIA_INSPECAO_DIAS=90",
		"SIPE_DIAS_ANTECEDENCIA_ALERTA=15",
		"JWT_SECRET=segredo-de-teste-com-pelo-menos-32-bytes!",
		// GreenMail (ServerSetupTest.SMTP) nos testes de e-mail; nos demais o envio falha e só é registrado em log.
		"SMTP_HOST=localhost", "SMTP_PORT=3025" })
public @interface TesteIntegracao {
}
