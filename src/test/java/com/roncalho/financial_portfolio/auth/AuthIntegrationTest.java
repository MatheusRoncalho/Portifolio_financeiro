package com.roncalho.financial_portfolio.auth;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.roncalho.financial_portfolio.model.enums.FuncaoConta;
import com.roncalho.financial_portfolio.repository.CategoriaRepository;
import com.roncalho.financial_portfolio.repository.ConfiguracaoCartaoRepository;
import com.roncalho.financial_portfolio.repository.ContaRepository;
import com.roncalho.financial_portfolio.repository.UsuarioRepository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("teste")
class AuthIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private UsuarioRepository usuarioRepository;

	@Autowired
	private CategoriaRepository categoriaRepository;

	@Autowired
	private ContaRepository contaRepository;

	@Autowired
	private ConfiguracaoCartaoRepository configuracaoCartaoRepository;

	@Test
	void registroProvisionaDadosInicializaJwtECategoriaECartao() throws Exception {
		String email = "teste-" + UUID.randomUUID() + "@example.com";

		MvcResult resultado = mockMvc.perform(post("/api/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"nome":"Usuario Teste","email":"%s","senha":"Senha123"}
						""".formatted(email)))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.token").isNotEmpty())
				.andExpect(jsonPath("$.tipo").value("Bearer"))
				.andExpect(jsonPath("$.usuario.email").value(email))
				.andReturn();

		JsonNode resposta = objectMapper.readTree(resultado.getResponse().getContentAsString());
		String token = resposta.get("token").asText();

		mockMvc.perform(get("/api/auth/me")
				.header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.email").value(email));

		var usuario = usuarioRepository.findByEmailIgnoreCase(email).orElseThrow();
		var categorias = categoriaRepository.findByUsuarioIdOrderByOrdemAsc(usuario.getId());
		var contas = contaRepository.findByUsuarioIdOrderByOrdemAsc(usuario.getId());
		var ciclo = configuracaoCartaoRepository.findById(usuario.getId()).orElseThrow();
		assertThat(categorias).hasSize(12);
		assertThat(categorias.stream().filter(categoria -> categoria.isExibirEmDespesas()).count()).isEqualTo(10);
		assertThat(categorias).allSatisfy(categoria -> assertThat(categoria.getOrcamentoMensal()).isEqualByComparingTo("0.00"));
		assertThat(contas).hasSize(5);
		assertThat(contas).allSatisfy(conta -> assertThat(conta.getSaldoInicial()).isEqualByComparingTo("0.00"));
		assertThat(contas.stream().filter(conta -> conta.getFuncao() == FuncaoConta.CARTAO_CREDITO).count()).isEqualTo(1);
		assertThat(contas.stream().filter(conta -> conta.getFuncao() == FuncaoConta.INVESTIMENTOS).count()).isEqualTo(1);
		assertThat(ciclo.getDiaFechamento()).isEqualTo(30);
		assertThat(ciclo.getDiaVencimento()).isEqualTo(6);
		assertThat(ciclo.getDiaDebitoAutomatico()).isEqualTo(6);

		mockMvc.perform(post("/api/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"nome":"Outro","email":"%s","senha":"Outra123"}
						""".formatted(email.toUpperCase())))
				.andExpect(status().isConflict());
	}

	@Test
	void loginERrosUsamMensagemPadrao() throws Exception {
		String email = "login-" + UUID.randomUUID() + "@example.com";
		mockMvc.perform(post("/api/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"nome":"Usuario Login","email":"%s","senha":"Senha123"}
						""".formatted(email)))
				.andExpect(status().isCreated());

		mockMvc.perform(post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email":"%s","senha":"Senha123"}
						""".formatted(email)))
				.andExpect(status().isOk());

		mockMvc.perform(post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email":"%s","senha":"errada"}
						""".formatted(email)))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("E-mail ou senha inválidos."));

		mockMvc.perform(post("/api/auth/login")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"email":"inexistente@example.com","senha":"Senha123"}
						""".formatted(email)))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.message").value("E-mail ou senha inválidos."));
	}

	@Test
	void validacoesRetornamFieldErrorsECampoDesconhecidoRetorna400() throws Exception {
		mockMvc.perform(post("/api/auth/register")
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
						{"nome":"Usuario","email":"usuario@example.com","senha":"curta","usuarioId":99}
						"""))
				.andExpect(status().isBadRequest());

		mockMvc.perform(get("/api/auth/me"))
				.andExpect(status().isUnauthorized());
	}
}
