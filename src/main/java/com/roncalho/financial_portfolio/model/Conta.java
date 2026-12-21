package com.roncalho.financial_portfolio.model;

import java.math.BigDecimal;

import com.roncalho.financial_portfolio.model.enums.FuncaoConta;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "contas")
@Getter
@Setter
@NoArgsConstructor
public class Conta {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "usuario_id", nullable = false)
	private Long usuarioId;

	@Column(nullable = false, length = 60)
	private String nome;

	@Enumerated(EnumType.STRING)
	@Column(length = 20)
	private FuncaoConta funcao;

	@Column(name = "saldo_inicial", nullable = false, precision = 14, scale = 2)
	private BigDecimal saldoInicial;

	@Column(nullable = false)
	private int ordem;
}
