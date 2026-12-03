package br.com.axwel.vendaservice.domain;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Um item da venda: o produto e quantas unidades dele foram vendidas.
 */
@Getter
@Setter
@NoArgsConstructor
public class ProdutoQuantidade {

	private Produto produto;

	private Integer quantidade = 0;

	private BigDecimal valorTotal = BigDecimal.ZERO;

	public ProdutoQuantidade(Produto produto) {
		this.produto = produto;
	}

	public void adicionar(int quantidade) {
		this.quantidade += quantidade;
		recalcular();
	}

	public void remover(int quantidade) {
		this.quantidade -= quantidade;
		recalcular();
	}

	// recalcula a partir de valor x quantidade, em vez de somar/subtrair aos poucos
	private void recalcular() {
		this.valorTotal = produto.getValor().multiply(BigDecimal.valueOf(this.quantidade));
	}
}
