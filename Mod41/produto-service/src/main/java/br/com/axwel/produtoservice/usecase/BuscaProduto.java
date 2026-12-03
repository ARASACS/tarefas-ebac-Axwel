package br.com.axwel.produtoservice.usecase;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import br.com.axwel.produtoservice.domain.Produto;
import br.com.axwel.produtoservice.domain.Produto.Status;
import br.com.axwel.produtoservice.exception.EntityNotFoundException;
import br.com.axwel.produtoservice.repository.IProdutoRepository;

@Service
public class BuscaProduto {

	private final IProdutoRepository produtoRepository;

	public BuscaProduto(IProdutoRepository produtoRepository) {
		this.produtoRepository = produtoRepository;
	}

	public Page<Produto> buscar(Pageable pageable) {
		return produtoRepository.findAll(pageable);
	}

	public Page<Produto> buscar(Pageable pageable, Status status) {
		return produtoRepository.findAllByStatus(pageable, status);
	}

	public Produto buscarPorCodigo(String codigo) {
		return produtoRepository.findByCodigo(codigo)
				.orElseThrow(() -> new EntityNotFoundException(Produto.class, "codigo", codigo));
	}
}
