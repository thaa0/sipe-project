package com.demo.sipe.arquitetura;

import static com.tngtech.archunit.base.DescribedPredicate.describe;
import static com.tngtech.archunit.base.DescribedPredicate.not;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAPackage;
import static com.tngtech.archunit.core.domain.JavaClass.Predicates.resideInAnyPackage;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import java.util.List;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.demo.sipe.compartilhado.domain.acesso.RequerPermissao;
import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaMethod;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchCondition;
import com.tngtech.archunit.lang.ArchRule;
import com.tngtech.archunit.lang.ConditionEvents;
import com.tngtech.archunit.lang.SimpleConditionEvent;
import com.tngtech.archunit.lang.CompositeArchRule;

/**
 * Regras da arquitetura hexagonal do monólito modular.
 */
@AnalyzeClasses(packages = "com.demo.sipe", importOptions = ImportOption.DoNotIncludeTests.class)
class ArquiteturaTests {

	private static final String BASE = "com.demo.sipe.";
	private static final List<String> MODULOS = List.of("autenticacao", "usuarios", "configuracao", "extintores",
			"qretiquetas", "inspecoes", "ocorrencias", "vencimentos", "notificacao", "checklist");

	@ArchTest
	static final ArchRule dominioNaoConheceFrameworksNemOutrasCamadas = noClasses()
			.that().resideInAPackage("..domain..")
			.should().dependOnClassesThat().resideInAnyPackage("org.springframework..", "jakarta..", "tools.jackson..",
					"com.fasterxml..", "..application..", "..adapter..", "..config..")
			.because("o domínio guarda só as regras de negócio, sem framework nem infraestrutura");

	@ArchTest
	static final ArchRule aplicacaoNaoConheceAdaptadores = noClasses()
			.that().resideInAPackage("..application..")
			.should().dependOnClassesThat(resideInAnyPackage("..adapter..", "..config..", "jakarta..")
					.or(resideInAPackage("org.springframework..")
							.and(not(resideInAPackage("org.springframework.transaction..")))))
			.because("a aplicação só conhece os ports; do Spring usa apenas o controle de transação");

	@ArchTest
	static final ArchRule portsSaoInterfaces = classes()
			.that().resideInAPackage("..application.port..")
			.and().areTopLevelClasses()
			.and(not(describe("records", (JavaClass c) -> c.isAssignableTo(Record.class))))
			.should().beInterfaces()
			.because("ports ligam a aplicação às implementações por interfaces");

	@ArchTest
	static final ArchRule servicosImplementamCasosDeUso = classes()
			.that().resideInAPackage("..application.service..")
			.and().areTopLevelClasses()
			.should(implementarPortDeEntrada())
			.because("cada serviço de aplicação implementa um caso de uso (port de entrada)");

	@ArchTest
	static final ArchRule adaptadoresDeEntradaNaoUsamAdaptadoresDeSaida = noClasses()
			.that().resideInAPackage("..adapter.in..")
			.should().dependOnClassesThat().resideInAPackage("..adapter.out..")
			.because("adaptadores de entrada chamam casos de uso, não a infraestrutura");

	@ArchTest
	static final ArchRule modulosSemCiclos = slices().matching(BASE + "(*)..").should().beFreeOfCycles();

	@ArchTest
	static final ArchRule modulosSoSeFalamPorPortsDeEntradaEModelo = CompositeArchRule.of(MODULOS.stream()
			.map(ArquiteturaTests::acessoExternoAoModulo)
			.toList());

	@ArchTest
	static final ArchRule controllersDeNegocioDeclaramPermissao = classes()
			.that().areAnnotatedWith(RestController.class)
			.and().resideOutsideOfPackages(BASE + "autenticacao..", BASE + "compartilhado..")
			.should(declararPermissaoEmTodosOsEndpoints())
			.because("cada endpoint de negócio aplica a matriz de permissões (SIPE-04)")
			.allowEmptyShould(true);

	private static ArchRule acessoExternoAoModulo(String modulo) {
		String pacote = BASE + modulo;
		return noClasses()
				.that().resideOutsideOfPackage(pacote + "..")
				.should().dependOnClassesThat(resideInAPackage(pacote + "..")
						.and(not(resideInAnyPackage(pacote + ".application.port.in..", pacote + ".domain.model..",
								pacote + ".domain.exception.."))))
				.because("outro módulo só pode usar os casos de uso e o modelo publicados de '" + modulo + "'")
				.allowEmptyShould(true);
	}

	private static ArchCondition<JavaClass> declararPermissaoEmTodosOsEndpoints() {
		return new ArchCondition<>("declarar @RequerPermissao na classe ou em todos os endpoints") {
			@Override
			public void check(JavaClass classe, ConditionEvents eventos) {
				if (classe.isAnnotatedWith(RequerPermissao.class)) {
					return;
				}
				for (JavaMethod metodo : classe.getMethods()) {
					boolean endpoint = metodo.isMetaAnnotatedWith(RequestMapping.class);
					if (endpoint && !metodo.isAnnotatedWith(RequerPermissao.class)) {
						eventos.add(SimpleConditionEvent.violated(metodo,
								metodo.getFullName() + " não declara @RequerPermissao"));
					}
				}
			}
		};
	}

	private static ArchCondition<JavaClass> implementarPortDeEntrada() {
		return new ArchCondition<>("implementar uma interface de application.port.in") {
			@Override
			public void check(JavaClass classe, ConditionEvents eventos) {
				boolean implementa = classe.getAllRawInterfaces().stream()
						.anyMatch(i -> i.getPackageName().contains(".application.port.in"));
				if (!implementa) {
					eventos.add(SimpleConditionEvent.violated(classe,
							classe.getName() + " não implementa nenhum port de entrada"));
				}
			}
		};
	}
}
