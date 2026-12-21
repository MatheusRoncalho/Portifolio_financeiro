package com.roncalho.financial_portfolio.dto.out;

import java.time.Instant;

public record AuthResponseDTO(
		String token,
		String tipo,
		Instant expiraEm,
		UsuarioResponseDTO usuario
) {
}
