package com.roncalho.financial_portfolio.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.roncalho.financial_portfolio.model.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
	List<Categoria> findByUsuarioIdOrderByOrdemAsc(Long usuarioId);
	boolean existsByUsuarioIdAndNomeIgnoreCase(Long usuarioId, String nome);
}
