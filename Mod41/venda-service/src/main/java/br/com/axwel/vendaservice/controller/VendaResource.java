package br.com.axwel.vendaservice.controller;

import javax.validation.Valid;
import javax.validation.constraints.Positive;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.axwel.vendaservice.domain.Venda;
import br.com.axwel.vendaservice.dto.VendaDTO;
import br.com.axwel.vendaservice.usecase.BuscaVenda;
import br.com.axwel.vendaservice.usecase.CadastroVenda;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/venda")
@Validated
public class VendaResource {

	private final BuscaVenda buscaVenda;

	private final CadastroVenda cadastroVenda;

	public VendaResource(BuscaVenda buscaVenda, CadastroVenda cadastroVenda) {
		this.buscaVenda = buscaVenda;
		this.cadastroVenda = cadastroVenda;
	}

	@GetMapping
	@Operation(summary = "Busca uma lista paginada de vendas")
	public ResponseEntity<Page<Venda>> buscar(Pageable pageable) {
		return ResponseEntity.ok(buscaVenda.buscar(pageable));
	}

	// Antes faltava o @PathVariable: o código chegava sempre null e a busca nunca encontrava nada
	@GetMapping("/{codigo}")
	@Operation(summary = "Busca uma venda pelo código")
	public ResponseEntity<Venda> buscarPorCodigo(@PathVariable String codigo) {
		return ResponseEntity.ok(buscaVenda.buscarPorCodigo(codigo));
	}

	@PostMapping
	@Operation(summary = "Inicia uma venda para um cliente cadastrado")
	public ResponseEntity<Venda> iniciar(@RequestBody @Valid VendaDTO venda) {
		return ResponseEntity.status(HttpStatus.CREATED).body(cadastroVenda.iniciar(venda));
	}

	@PostMapping("/{id}/{codigoProduto}/{quantidade}/adicionarProduto")
	@Operation(summary = "Adiciona unidades de um produto a uma venda iniciada")
	public ResponseEntity<Venda> adicionarProduto(@PathVariable String id, @PathVariable String codigoProduto,
			@PathVariable @Positive int quantidade) {
		return ResponseEntity.ok(cadastroVenda.adicionarProduto(id, codigoProduto, quantidade));
	}

	@PostMapping("/{id}/{codigoProduto}/{quantidade}/removerProduto")
	@Operation(summary = "Remove unidades de um produto de uma venda iniciada")
	public ResponseEntity<Venda> removerProduto(@PathVariable String id, @PathVariable String codigoProduto,
			@PathVariable @Positive int quantidade) {
		return ResponseEntity.ok(cadastroVenda.removerProduto(id, codigoProduto, quantidade));
	}

	@PutMapping("/{id}/finalizar")
	@Operation(summary = "Finaliza uma venda iniciada")
	public ResponseEntity<Venda> finalizar(@PathVariable String id) {
		return ResponseEntity.ok(cadastroVenda.finalizar(id));
	}

	@PutMapping("/{id}/cancelar")
	@Operation(summary = "Cancela uma venda iniciada")
	public ResponseEntity<Venda> cancelar(@PathVariable String id) {
		return ResponseEntity.ok(cadastroVenda.cancelar(id));
	}
}
