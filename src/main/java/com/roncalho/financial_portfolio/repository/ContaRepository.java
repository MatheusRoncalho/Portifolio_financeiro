package com.roncalho.financial_portfolio.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.roncalho.financial_portfolio.model.Conta;

public interface ContaRepository extends JpaRepository<Conta, Long> {
	List<Conta> findByUsuarioIdOrderByOrdemAsc(Long usuarioId);
	boolean existsByUsuarioIdAndNomeIgnoreCase(Long usuarioId, String nome);
}
