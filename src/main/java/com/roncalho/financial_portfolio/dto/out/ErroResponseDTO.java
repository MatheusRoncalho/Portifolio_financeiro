package com.roncalho.financial_portfolio.dto.out;

import java.time.Instant;
import java.util.List;

public record ErroResponseDTO(
		Instant timestamp,
		int status,
		String error,
		String message,
		String path,
		List<FieldErrorDTO> fieldErrors
) {
	public record FieldErrorDTO(String field, String message) {
	}
}
