package com.roncalho.financial_portfolio.security;

import java.time.Instant;
import java.util.Date;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import com.roncalho.financial_portfolio.config.AppProperties;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;

@Service
public class JwtService {
	private final String segredo;
	private final long expiracaoMs;
	private SecretKey chave;

	@Autowired
	public JwtService(AppProperties props) {
		this(props.jwtSecret(), props.jwtExpirationMs());
	}

	public JwtService(String segredo, long expiracaoMs) {
		this.segredo = segredo;
		this.expiracaoMs = expiracaoMs;
	}

	@PostConstruct
	public void init() {
		if (segredo == null || segredo.isBlank()) {
			throw new IllegalStateException("JWT_SECRET não configurado.");
		}
		byte[] bytes;
		try {
			bytes = Decoders.BASE64.decode(segredo);
		} catch (RuntimeException excecao) {
			throw new IllegalStateException("JWT_SECRET inválido: deve ser base64.", excecao);
		}
		if (bytes.length < 32) {
			throw new IllegalStateException("JWT_SECRET deve decodificar para pelo menos 32 bytes.");
		}
		chave = Keys.hmacShaKeyFor(bytes);
	}

	public String gerarToken(Long usuarioId, String email) {
		Instant agora = Instant.now();
		Instant expiracao = agora.plusMillis(expiracaoMs);
		return Jwts.builder()
				.subject(String.valueOf(usuarioId))
				.claim("email", email)
				.issuer("carteira-web")
				.issuedAt(Date.from(agora))
				.expiration(Date.from(expiracao))
				.signWith(chave)
				.compact();
	}

	public Instant expiracao(String token) {
		return validarToken(token).getPayload().getExpiration().toInstant();
	}

	public Jws<Claims> validarToken(String token) {
		return Jwts.parser()
				.verifyWith(chave)
				.requireIssuer("carteira-web")
				.build()
				.parseSignedClaims(token);
	}
}
