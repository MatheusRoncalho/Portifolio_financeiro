package com.roncalho.financial_portfolio.dto.in;

import jakarta.validation.constraints.NotBlank;

public record LoginRequestDTO(
		@NotBlank String email,
		@NotBlank String senha
) {
}
