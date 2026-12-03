package br.com.axwel.vendaservice.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Venda e suas regras: só uma venda INICIADA pode ser alterada, finalizada ou cancelada.
 */
@Document(collection = "venda")
@Getter
@Setter
@NoArgsConstructor
public class Venda {

	public enum Status {
		INICIADA, CONCLUIDA, CANCELADA
	}

	@Id
	private String id;

	@Indexed(unique = true)
	private String codigo;

	private String clienteId;

	private List<ProdutoQuantidade> produtos = new ArrayList<>();

	private BigDecimal valorTotal = BigDecimal.ZERO;

	private Instant dataVenda;

	private Status status;

	public static Venda iniciar(String codigo, String clienteId, Instant dataVenda) {
		Venda venda = new Venda();
		venda.codigo = codigo;
		venda.clienteId = clienteId;
		venda.dataVenda = dataVenda != null ? dataVenda : Instant.now();
		venda.status = Status.INICIADA;
		return venda;
	}

	public void adicionarProduto(Produto produto, int quantidade) {
		validarStatus();
		validarQuantidade(quantidade);
		ProdutoQuantidade item = buscarItem(produto.getCodigo()).orElseGet(() -> {
			ProdutoQuantidade novo = new ProdutoQuantidade(produto);
			produtos.add(novo);
			return novo;
		});
		item.adicionar(quantidade);
		recalcularValorTotal();
	}

	public void removerProduto(String codigoProduto, int quantidade) {
		validarStatus();
		validarQuantidade(quantidade);
		ProdutoQuantidade item = buscarItem(codigoProduto).orElseThrow(
				() -> new IllegalArgumentException("O produto " + codigoProduto + " não faz parte desta venda"));
		if (item.getQuantidade() > quantidade) {
			item.remover(quantidade);
		} else {
			produtos.remove(item);
		}
		recalcularValorTotal();
	}

	public void finalizar() {
		validarStatus();
		if (produtos.isEmpty()) {
			throw new UnsupportedOperationException("Não é possível finalizar uma venda sem produtos");
		}
		status = Status.CONCLUIDA;
	}

	public void cancelar() {
		validarStatus();
		status = Status.CANCELADA;
	}

	public int getQuantidadeTotalProdutos() {
		return produtos.stream().mapToInt(ProdutoQuantidade::getQuantidade).sum();
	}

	private void validarStatus() {
		if (status != Status.INICIADA) {
			throw new UnsupportedOperationException("Não é possível alterar uma venda " + status);
		}
	}

	private static void validarQuantidade(int quantidade) {
		if (quantidade <= 0) {
			throw new IllegalArgumentException("A quantidade deve ser maior que zero");
		}
	}

	private Optional<ProdutoQuantidade> buscarItem(String codigoProduto) {
		return produtos.stream().filter(p -> p.getProduto().getCodigo().equals(codigoProduto)).findFirst();
	}

	private void recalcularValorTotal() {
		valorTotal = produtos.stream().map(ProdutoQuantidade::getValorTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
	}
}
