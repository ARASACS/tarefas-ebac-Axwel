package br.com.axwel.vendaservice.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class VendaTest {

	private Venda venda;
	private Produto camiseta;
	private Produto bone;

	@BeforeEach
	void setUp() {
		venda = Venda.iniciar("V001", "cliente-1", null);
		camiseta = Produto.builder().codigo("CAM01").valor(new BigDecimal("50.00")).status("ATIVO").build();
		bone = Produto.builder().codigo("BON01").valor(new BigDecimal("30.00")).status("ATIVO").build();
	}

	@Test
	void vendaComecaIniciadaComDataPreenchida() {
		assertEquals(Venda.Status.INICIADA, venda.getStatus());
		assertTrue(venda.getDataVenda() != null);
	}

	@Test
	void adicionarOMesmoProdutoSomaAQuantidade() {
		venda.adicionarProduto(camiseta, 2);
		venda.adicionarProduto(camiseta, 1);
		venda.adicionarProduto(bone, 1);

		assertEquals(2, venda.getProdutos().size());
		assertEquals(4, venda.getQuantidadeTotalProdutos());
		assertEquals(new BigDecimal("180.00"), venda.getValorTotal());
	}

	@Test
	void removerParteDaQuantidadeRecalculaOTotal() {
		venda.adicionarProduto(camiseta, 3);

		venda.removerProduto("CAM01", 1);

		assertEquals(2, venda.getQuantidadeTotalProdutos());
		assertEquals(new BigDecimal("100.00"), venda.getValorTotal());
	}

	@Test
	void removerTodaAQuantidadeTiraOProdutoDaVenda() {
		venda.adicionarProduto(camiseta, 2);

		venda.removerProduto("CAM01", 5);

		assertTrue(venda.getProdutos().isEmpty());
		assertEquals(BigDecimal.ZERO, venda.getValorTotal());
	}

	@Test
	void removerProdutoQueNaoEstaNaVendaFalha() {
		assertThrows(IllegalArgumentException.class, () -> venda.removerProduto("XYZ", 1));
	}

	@Test
	void quantidadeZeroOuNegativaFalha() {
		assertThrows(IllegalArgumentException.class, () -> venda.adicionarProduto(camiseta, 0));
		assertThrows(IllegalArgumentException.class, () -> venda.adicionarProduto(camiseta, -2));
	}

	@Test
	void naoFinalizaVendaSemProdutos() {
		assertThrows(UnsupportedOperationException.class, venda::finalizar);
	}

	@Test
	void vendaFinalizadaNaoPodeSerAlterada() {
		venda.adicionarProduto(camiseta, 1);
		venda.finalizar();

		assertEquals(Venda.Status.CONCLUIDA, venda.getStatus());
		assertThrows(UnsupportedOperationException.class, () -> venda.adicionarProduto(bone, 1));
		assertThrows(UnsupportedOperationException.class, venda::cancelar);
	}
}
