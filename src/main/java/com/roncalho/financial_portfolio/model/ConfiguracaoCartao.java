package com.roncalho.financial_portfolio.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "configuracoes_cartao")
@Getter
@Setter
@NoArgsConstructor
public class ConfiguracaoCartao {
	@Id
	@Column(name = "usuario_id")
	private Long usuarioId;

	@Column(name = "dia_fechamento", nullable = false)
	private int diaFechamento;

	@Column(name = "dia_vencimento", nullable = false)
	private int diaVencimento;

	@Column(name = "dia_debito_automatico", nullable = false)
	private int diaDebitoAutomatico;
}
