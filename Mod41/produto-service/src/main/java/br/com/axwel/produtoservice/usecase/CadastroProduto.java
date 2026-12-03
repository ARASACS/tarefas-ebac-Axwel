package br.com.axwel.produtoservice.usecase;

import org.springframework.stereotype.Service;

import br.com.axwel.produtoservice.domain.Produto;
import br.com.axwel.produtoservice.domain.Produto.Status;
import br.com.axwel.produtoservice.exception.BadRequestException;
import br.com.axwel.produtoservice.exception.EntityNotFoundException;
import br.com.axwel.produtoservice.repository.IProdutoRepository;

@Service
public class CadastroProduto {

	private final IProdutoRepository produtoRepository;

	public CadastroProduto(IProdutoRepository produtoRepository) {
		this.produtoRepository = produtoRepository;
	}

	public Produto cadastrar(Produto produto) {
		produto.setId(null);
		produto.setStatus(Status.ATIVO);
		return produtoRepository.insert(produto);
	}

	public Produto atualizar(Produto produto) {
		if (produto.getId() == null) {
			throw new BadRequestException("Informe o id do produto que será atualizado");
		}
		Produto atual = buscarPorId(produto.getId());
		// o status só muda pelo cadastro/remoção, não pelo PUT
		produto.setStatus(atual.getStatus());
		return produtoRepository.save(produto);
	}

	/**
	 * Remoção lógica: o produto fica INATIVO para não quebrar vendas antigas que o referenciam.
	 */
	public void remover(String id) {
		Produto produto = buscarPorId(id);
		produto.setStatus(Status.INATIVO);
		produtoRepository.save(produto);
	}

	private Produto buscarPorId(String id) {
		return produtoRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException(Produto.class, "id", id));
	}
}
