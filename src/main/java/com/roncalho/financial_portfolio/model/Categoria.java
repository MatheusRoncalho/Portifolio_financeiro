package com.roncalho.financial_portfolio.model;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "categorias")
@Getter
@Setter
@NoArgsConstructor
public class Categoria {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "usuario_id", nullable = false)
	private Long usuarioId;

	@Column(nullable = false, length = 60)
	private String nome;

	@Column(name = "exibir_em_despesas", nullable = false)
	private boolean exibirEmDespesas;

	@Column(name = "orcamento_mensal", nullable = false, precision = 14, scale = 2)
	private BigDecimal orcamentoMensal;

	@Column(nullable = false)
	private int ordem;
}
