package com.roncalho.financial_portfolio.exceptions;

import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import com.roncalho.financial_portfolio.dto.out.ErroResponseDTO;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {
	private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErroResponseDTO> validacao(
			MethodArgumentNotValidException excecao,
			HttpServletRequest request
	) {
		List<ErroResponseDTO.FieldErrorDTO> erros = excecao.getBindingResult().getFieldErrors().stream()
				.map(erro -> new ErroResponseDTO.FieldErrorDTO(erro.getField(), erro.getDefaultMessage()))
				.toList();
		return resposta(HttpStatus.BAD_REQUEST, "Requisição inválida.", request, erros);
	}

	@ExceptionHandler({
			HttpMessageNotReadableException.class,
			MethodArgumentTypeMismatchException.class
	})
	public ResponseEntity<ErroResponseDTO> jsonOuParametro(
			RuntimeException excecao,
			HttpServletRequest request
	) {
		return resposta(HttpStatus.BAD_REQUEST, "Requisição inválida.", request, List.of());
	}

	@ExceptionHandler(BadCredentialsException.class)
	public ResponseEntity<ErroResponseDTO> credenciais(
			BadCredentialsException excecao,
			HttpServletRequest request
	) {
		return resposta(HttpStatus.UNAUTHORIZED, "E-mail ou senha inválidos.", request, List.of());
	}

	@ExceptionHandler(RecursoNaoEncontradoException.class)
	public ResponseEntity<ErroResponseDTO> naoEncontrado(
			RecursoNaoEncontradoException excecao,
			HttpServletRequest request
	) {
		return resposta(HttpStatus.NOT_FOUND, excecao.getMessage(), request, List.of());
	}

	@ExceptionHandler(ConflitoException.class)
	public ResponseEntity<ErroResponseDTO> conflito(
			ConflitoException excecao,
			HttpServletRequest request
	) {
		return resposta(HttpStatus.CONFLICT, excecao.getMessage(), request, List.of());
	}

	@ExceptionHandler(RegraDeNegocioException.class)
	public ResponseEntity<ErroResponseDTO> regra(
			RegraDeNegocioException excecao,
			HttpServletRequest request
	) {
		return resposta(HttpStatus.UNPROCESSABLE_ENTITY, excecao.getMessage(), request, List.of());
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ErroResponseDTO> integridade(
			DataIntegrityViolationException excecao,
			HttpServletRequest request
	) {
		return resposta(HttpStatus.CONFLICT, "Conflito de dados.", request, List.of());
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErroResponseDTO> interno(
			Exception excecao,
			HttpServletRequest request
	) {
		LOG.error("Erro interno", excecao);
		return resposta(HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno.", request, List.of());
	}

	private ResponseEntity<ErroResponseDTO> resposta(
			HttpStatus status,
			String mensagem,
			HttpServletRequest request,
			List<ErroResponseDTO.FieldErrorDTO> erros
	) {
		ErroResponseDTO body = new ErroResponseDTO(
				Instant.now(),
				status.value(),
				status.getReasonPhrase(),
				mensagem,
				request.getRequestURI(),
				erros
		);
		return ResponseEntity.status(status).body(body);
	}
}
