package com.roncalho.financial_portfolio.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.roncalho.financial_portfolio.dto.in.LoginRequestDTO;
import com.roncalho.financial_portfolio.dto.in.RegistroRequestDTO;
import com.roncalho.financial_portfolio.dto.out.AuthResponseDTO;
import com.roncalho.financial_portfolio.dto.out.UsuarioResponseDTO;
import com.roncalho.financial_portfolio.exceptions.RecursoNaoEncontradoException;
import com.roncalho.financial_portfolio.model.Usuario;
import com.roncalho.financial_portfolio.repository.UsuarioRepository;
import com.roncalho.financial_portfolio.security.UsuarioAtual;
import com.roncalho.financial_portfolio.service.AuthService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
	private final AuthService authService;
	private final UsuarioRepository usuarioRepository;
	private final UsuarioAtual usuarioAtual;

	public AuthController(
			AuthService authService,
			UsuarioRepository usuarioRepository,
			UsuarioAtual usuarioAtual
	) {
		this.authService = authService;
		this.usuarioRepository = usuarioRepository;
		this.usuarioAtual = usuarioAtual;
	}

	@PostMapping("/register")
	@ResponseStatus(HttpStatus.CREATED)
	public AuthResponseDTO registrar(@Valid @RequestBody RegistroRequestDTO request) {
		return authService.registrar(request);
	}

	@PostMapping("/login")
	public AuthResponseDTO login(@Valid @RequestBody LoginRequestDTO request) {
		return authService.login(request);
	}

	@GetMapping("/me")
	public UsuarioResponseDTO me() {
		Usuario usuario = usuarioRepository.findById(usuarioAtual.id())
				.orElseThrow(() -> new RecursoNaoEncontradoException("Usuário não encontrado."));
		return new UsuarioResponseDTO(usuario.getId(), usuario.getNome(), usuario.getEmail());
	}
}
