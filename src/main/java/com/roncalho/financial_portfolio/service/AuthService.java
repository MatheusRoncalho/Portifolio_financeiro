package com.roncalho.financial_portfolio.service;

import java.time.Clock;
import java.time.Instant;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.roncalho.financial_portfolio.dto.in.LoginRequestDTO;
import com.roncalho.financial_portfolio.dto.in.RegistroRequestDTO;
import com.roncalho.financial_portfolio.dto.out.AuthResponseDTO;
import com.roncalho.financial_portfolio.dto.out.UsuarioResponseDTO;
import com.roncalho.financial_portfolio.exceptions.ConflitoException;
import com.roncalho.financial_portfolio.model.Usuario;
import com.roncalho.financial_portfolio.repository.UsuarioRepository;
import com.roncalho.financial_portfolio.security.JwtService;

@Service
public class AuthService {
	private static final String HASH_FALSO =
			"$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy";

	private final UsuarioRepository usuarioRepository;
	private final UsuarioOnboardingService onboardingService;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;
	private final Clock clock;

	public AuthService(
			UsuarioRepository usuarioRepository,
			UsuarioOnboardingService onboardingService,
			PasswordEncoder passwordEncoder,
			JwtService jwtService,
			Clock clock
	) {
		this.usuarioRepository = usuarioRepository;
		this.onboardingService = onboardingService;
		this.passwordEncoder = passwordEncoder;
		this.jwtService = jwtService;
		this.clock = clock;
	}

	@Transactional
	public AuthResponseDTO registrar(RegistroRequestDTO request) {
		String email = normalizarEmail(request.email());
		if (usuarioRepository.existsByEmailIgnoreCase(email)) {
			throw new ConflitoException("E-mail já cadastrado.");
		}

		Usuario usuario = new Usuario();
		usuario.setNome(request.nome().trim());
		usuario.setEmail(email);
		usuario.setSenhaHash(passwordEncoder.encode(request.senha()));
		usuario.setCriadoEm(Instant.now(clock));

		try {
			usuarioRepository.saveAndFlush(usuario);
		} catch (DataIntegrityViolationException excecao) {
			throw new ConflitoException("E-mail já cadastrado.");
		}
		onboardingService.provisionar(usuario);
		return criarResposta(usuario);
	}

	public AuthResponseDTO login(LoginRequestDTO request) {
		String email = normalizarEmail(request.email());
		Usuario usuario = usuarioRepository.findByEmailIgnoreCase(email).orElse(null);
		String hash = usuario == null ? HASH_FALSO : usuario.getSenhaHash();
		boolean senhaCorreta = passwordEncoder.matches(request.senha(), hash);
		if (usuario == null || !senhaCorreta) {
			throw new BadCredentialsException("E-mail ou senha inválidos.");
		}
		return criarResposta(usuario);
	}

	private AuthResponseDTO criarResposta(Usuario usuario) {
		String token = jwtService.gerarToken(usuario.getId(), usuario.getEmail());
		Instant expiracao = jwtService.expiracao(token);
		return new AuthResponseDTO(
				token,
				"Bearer",
				expiracao,
				new UsuarioResponseDTO(usuario.getId(), usuario.getNome(), usuario.getEmail())
		);
	}

	private String normalizarEmail(String email) {
		return email.trim().toLowerCase();
	}
}
