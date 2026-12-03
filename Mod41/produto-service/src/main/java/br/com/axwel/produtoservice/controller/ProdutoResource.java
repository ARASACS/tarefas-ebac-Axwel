package br.com.axwel.produtoservice.controller;

import javax.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.axwel.produtoservice.domain.Produto;
import br.com.axwel.produtoservice.domain.Produto.Status;
import br.com.axwel.produtoservice.usecase.BuscaProduto;
import br.com.axwel.produtoservice.usecase.CadastroProduto;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/produto")
public class ProdutoResource {

	private final BuscaProduto buscaProduto;

	private final CadastroProduto cadastroProduto;

	public ProdutoResource(BuscaProduto buscaProduto, CadastroProduto cadastroProduto) {
		this.buscaProduto = buscaProduto;
		this.cadastroProduto = cadastroProduto;
	}

	@GetMapping
	@Operation(summary = "Busca uma lista paginada de produtos")
	public ResponseEntity<Page<Produto>> buscar(Pageable pageable) {
		return ResponseEntity.ok(buscaProduto.buscar(pageable));
	}

	@GetMapping("/status/{status}")
	@Operation(summary = "Busca uma lista paginada de produtos por status")
	public ResponseEntity<Page<Produto>> buscarPorStatus(Pageable pageable, @PathVariable Status status) {
		return ResponseEntity.ok(buscaProduto.buscar(pageable, status));
	}

	// Antes faltava o @PathVariable: o código chegava sempre null e a busca nunca encontrava nada
	@GetMapping("/{codigo}")
	@Operation(summary = "Busca um produto pelo código")
	public ResponseEntity<Produto> buscarPorCodigo(@PathVariable String codigo) {
		return ResponseEntity.ok(buscaProduto.buscarPorCodigo(codigo));
	}

	@PostMapping
	@Operation(summary = "Cadastra um produto (entra como ATIVO)")
	public ResponseEntity<Produto> cadastrar(@RequestBody @Valid Produto produto) {
		return ResponseEntity.status(HttpStatus.CREATED).body(cadastroProduto.cadastrar(produto));
	}

	@PutMapping
	@Operation(summary = "Atualiza um produto existente (o id é obrigatório)")
	public ResponseEntity<Produto> atualizar(@RequestBody @Valid Produto produto) {
		return ResponseEntity.ok(cadastroProduto.atualizar(produto));
	}

	@DeleteMapping("/{id}")
	@Operation(summary = "Inativa um produto pelo id (o registro é mantido para o histórico de vendas)")
	public ResponseEntity<Void> remover(@PathVariable String id) {
		cadastroProduto.remover(id);
		return ResponseEntity.noContent().build();
	}
}
