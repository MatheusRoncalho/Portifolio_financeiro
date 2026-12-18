package com.roncalho.financial_portfolio.config;

import java.util.List;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("app")
public record AppProperties(
		String jwtSecret,
		long jwtExpirationMs,
		String timezone,
		Cors cors,
		DebitoAutomatico debitoAutomatico
) {
	public record Cors(List<String> allowedOrigins) {
	}

	public record DebitoAutomatico(boolean habilitado, String cron) {
	}
}
