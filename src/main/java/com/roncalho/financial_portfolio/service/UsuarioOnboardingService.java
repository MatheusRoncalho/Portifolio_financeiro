package com.roncalho.financial_portfolio.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.roncalho.financial_portfolio.model.Categoria;
import com.roncalho.financial_portfolio.model.ConfiguracaoCartao;
import com.roncalho.financial_portfolio.model.Conta;
import com.roncalho.financial_portfolio.model.Usuario;
import com.roncalho.financial_portfolio.model.enums.FuncaoConta;
import com.roncalho.financial_portfolio.repository.CategoriaRepository;
import com.roncalho.financial_portfolio.repository.ConfiguracaoCartaoRepository;
import com.roncalho.financial_portfolio.repository.ContaRepository;

@Service
public class UsuarioOnboardingService {
	private final CategoriaRepository categoriaRepository;
	private final ContaRepository contaRepository;
	private final ConfiguracaoCartaoRepository configuracaoCartaoRepository;

	public UsuarioOnboardingService(
			CategoriaRepository categoriaRepository,
			ContaRepository contaRepository,
			ConfiguracaoCartaoRepository configuracaoCartaoRepository
	) {
		this.categoriaRepository = categoriaRepository;
		this.contaRepository = contaRepository;
		this.configuracaoCartaoRepository = configuracaoCartaoRepository;
	}

	@Transactional
	public void provisionar(Usuario usuario) {
		String[] categorias = {
				"Moradia", "Alimentação", "Transporte", "Saúde", "Educação",
				"Lazer", "Assinaturas", "Compras", "Impostos / Taxas", "Outros Gastos",
				"Salário / Renda", "Aportes / Investimentos"
		};

		for (int i = 0; i < categorias.length; i++) {
			Categoria categoria = new Categoria();
			categoria.setUsuarioId(usuario.getId());
			categoria.setNome(categorias[i]);
			categoria.setExibirEmDespesas(i < 10);
			categoria.setOrcamentoMensal(BigDecimal.ZERO.setScale(2));
			categoria.setOrdem(i + 1);
			categoriaRepository.save(categoria);
		}

		String[] contas = {
				"Conta Principal", "VA/VR", "Cartão de Crédito",
				"Investimentos", "Dinheiro / Reserva"
		};
		for (int i = 0; i < contas.length; i++) {
			Conta conta = new Conta();
			conta.setUsuarioId(usuario.getId());
			conta.setNome(contas[i]);
			conta.setSaldoInicial(BigDecimal.ZERO.setScale(2));
			conta.setOrdem(i + 1);
			if (i == 2) {
				conta.setFuncao(FuncaoConta.CARTAO_CREDITO);
			} else if (i == 3) {
				conta.setFuncao(FuncaoConta.INVESTIMENTOS);
			}
			contaRepository.save(conta);
		}

		ConfiguracaoCartao configuracao = new ConfiguracaoCartao();
		configuracao.setUsuarioId(usuario.getId());
		configuracao.setDiaFechamento(30);
		configuracao.setDiaVencimento(6);
		configuracao.setDiaDebitoAutomatico(6);
		configuracaoCartaoRepository.save(configuracao);
	}
}
