package com.demo.sipe;

import static org.assertj.core.api.Assertions.assertThat;

import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

@TesteIntegracao
class SipeApplicationTests {

	@Autowired
	private Flyway flyway;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void contextoSobeEAplicaBaselineDoFlyway() {
		assertThat(flyway.info().current()).isNotNull();
		Boolean sucesso = jdbcTemplate.queryForObject(
				"select success from flyway_schema_history where version = '1'", Boolean.class);
		assertThat(sucesso).isTrue();
		Integer falhas = jdbcTemplate.queryForObject(
				"select count(*) from flyway_schema_history where not success", Integer.class);
		assertThat(falhas).isZero();
	}

}
