package com.roncalho.financial_portfolio.security;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class UsuarioAtual {
	public Long id() {
		Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
		if (principal instanceof UsuarioAutenticado usuario) {
			return usuario.id();
		}
		throw new IllegalStateException("Usuário não autenticado.");
	}

	public String email() {
		Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
		if (principal instanceof UsuarioAutenticado usuario) {
			return usuario.email();
		}
		throw new IllegalStateException("Usuário não autenticado.");
	}
}
