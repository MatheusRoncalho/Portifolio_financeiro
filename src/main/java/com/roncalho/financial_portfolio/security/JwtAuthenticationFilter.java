package com.roncalho.financial_portfolio.security;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.roncalho.financial_portfolio.repository.UsuarioRepository;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
	private final JwtService jwtService;
	private final UsuarioRepository usuarioRepository;

	public JwtAuthenticationFilter(JwtService jwtService, UsuarioRepository usuarioRepository) {
		this.jwtService = jwtService;
		this.usuarioRepository = usuarioRepository;
	}

	@Override
	protected void doFilterInternal(
			HttpServletRequest request,
			HttpServletResponse response,
			FilterChain filterChain
	) throws ServletException, IOException {
		String authorization = request.getHeader("Authorization");
		if (authorization != null && authorization.startsWith("Bearer ")) {
			String token = authorization.substring(7);
			try {
				Jws<Claims> jws = jwtService.validarToken(token);
				Long usuarioId = Long.parseLong(jws.getPayload().getSubject());
				String email = jws.getPayload().get("email", String.class);
				if (usuarioRepository.existsById(usuarioId)) {
					UsuarioAutenticado usuario = new UsuarioAutenticado(usuarioId, email);
					UsernamePasswordAuthenticationToken autenticacao =
							new UsernamePasswordAuthenticationToken(usuario, null, java.util.List.of());
					SecurityContextHolder.getContext().setAuthentication(autenticacao);
				}
			} catch (RuntimeException ignored) {
				SecurityContextHolder.clearContext();
			}
		}
		filterChain.doFilter(request, response);
	}
}
