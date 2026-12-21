package com.roncalho.financial_portfolio.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

	@Test
	void geraValidaERejeitaTokensInvalidos() {
		JwtService jwt = new JwtService(
				"Y2FydGVpcmEtd2ViOjpzZWdyZWRvLXNvbWVudGUtcGFyYS10ZXN0ZXM6Om5hby11",
				3600000
		);
		jwt.init();

		String token = jwt.gerarToken(12L, "teste@example.com");

		assertThat(jwt.validarToken(token).getPayload().getSubject()).isEqualTo("12");
		String alterado = token.substring(0, token.length() - 1)
				+ (token.endsWith("a") ? "b" : "a");
		assertThatThrownBy(() -> jwt.validarToken(alterado))
				.isInstanceOf(io.jsonwebtoken.JwtException.class);
	}

	@Test
	void segredoCurtoFalhaNaInicializacao() {
		JwtService jwt = new JwtService("c2VjcmV0", 3600000);
		assertThatThrownBy(jwt::init)
				.isInstanceOf(IllegalStateException.class)
				.hasMessageContaining("32 bytes");
	}
}
