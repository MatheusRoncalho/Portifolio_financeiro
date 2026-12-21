package com.roncalho.financial_portfolio.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.roncalho.financial_portfolio.model.ConfiguracaoCartao;

public interface ConfiguracaoCartaoRepository extends JpaRepository<ConfiguracaoCartao, Long> {
}
