package br.com.axwel.produtoservice.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import br.com.axwel.produtoservice.domain.Produto;
import br.com.axwel.produtoservice.usecase.BuscaProduto;
import br.com.axwel.produtoservice.usecase.CadastroProduto;

@WebMvcTest(ProdutoResource.class)
class ProdutoResourceTest {

	@Autowired
	private MockMvc mvc;

	@MockBean
	private BuscaProduto buscaProduto;

	@MockBean
	private CadastroProduto cadastroProduto;

	@Test
	void buscarPorCodigoRecebeOCodigoDaUrl() throws Exception {
		// Com o bug antigo (sem @PathVariable) o serviço era chamado com null
		when(buscaProduto.buscarPorCodigo("CAM01"))
				.thenReturn(Produto.builder().codigo("CAM01").valor(new BigDecimal("49.90")).build());

		mvc.perform(get("/produto/CAM01"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.codigo").value("CAM01"));

		verify(buscaProduto).buscarPorCodigo("CAM01");
	}

	@Test
	void cadastrarProdutoSemValorRetorna400() throws Exception {
		String semValor = "{\"codigo\":\"CAM01\",\"nome\":\"Camiseta\",\"descricao\":\"Camiseta branca\"}";

		mvc.perform(post("/produto").contentType(MediaType.APPLICATION_JSON).content(semValor))
				.andExpect(status().isBadRequest());

		verify(cadastroProduto, never()).cadastrar(any());
	}

	@Test
	void removerRetorna204() throws Exception {
		mvc.perform(delete("/produto/abc")).andExpect(status().isNoContent());

		verify(cadastroProduto).remover("abc");
	}
}
