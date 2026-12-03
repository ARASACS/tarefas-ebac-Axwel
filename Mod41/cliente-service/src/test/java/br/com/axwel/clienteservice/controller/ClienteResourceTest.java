package br.com.axwel.clienteservice.controller;

import static org.hamcrest.Matchers.hasItem;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import br.com.axwel.clienteservice.domain.Cliente;
import br.com.axwel.clienteservice.exception.EntityNotFoundException;
import br.com.axwel.clienteservice.usecase.BuscaCliente;
import br.com.axwel.clienteservice.usecase.CadastroCliente;

/**
 * Testa a camada HTTP (rotas, validação e erros) sem subir o Mongo.
 */
@WebMvcTest(ClienteResource.class)
class ClienteResourceTest {

	private static final String CLIENTE_VALIDO = "{\"nome\":\"Maria\",\"cpf\":12345678900,\"tel\":11999990000,"
			+ "\"email\":\"maria@email.com\",\"end\":\"Rua A\",\"numero\":10,\"cidade\":\"São Paulo\",\"estado\":\"SP\"}";

	@Autowired
	private MockMvc mvc;

	@MockBean
	private BuscaCliente buscaCliente;

	@MockBean
	private CadastroCliente cadastroCliente;

	@Test
	void buscarPorIdRetornaOCliente() throws Exception {
		when(buscaCliente.buscarPorId("1")).thenReturn(Cliente.builder().id("1").nome("Maria").build());

		mvc.perform(get("/cliente/1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.nome").value("Maria"));
	}

	@Test
	void buscarClienteInexistenteRetorna404() throws Exception {
		when(buscaCliente.buscarPorId("2")).thenThrow(new EntityNotFoundException(Cliente.class, "id", "2"));

		mvc.perform(get("/cliente/2"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.message").value("Cliente não encontrado(a) para id=2"));
	}

	@Test
	void isCadastradoRespondeNaRotaUsadaPeloServicoDeVendas() throws Exception {
		when(buscaCliente.isCadastrado("1")).thenReturn(true);

		mvc.perform(get("/cliente/isCadastrado/1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$").value(true));
	}

	@Test
	void cadastrarClienteValidoRetorna201() throws Exception {
		when(cadastroCliente.cadastrar(any())).thenAnswer(inv -> {
			Cliente c = inv.getArgument(0);
			c.setId("abc");
			return c;
		});

		mvc.perform(post("/cliente").contentType(MediaType.APPLICATION_JSON).content(CLIENTE_VALIDO))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.id").value("abc"));
	}

	@Test
	void cadastrarComEmailInvalidoRetorna400SemSalvar() throws Exception {
		String invalido = CLIENTE_VALIDO.replace("maria@email.com", "email-sem-arroba");

		mvc.perform(post("/cliente").contentType(MediaType.APPLICATION_JSON).content(invalido))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.subErrors[*].field", hasItem("email")));

		verify(cadastroCliente, never()).cadastrar(any());
	}
}
