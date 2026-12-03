package br.com.axwel.clienteservice.controller;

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

import br.com.axwel.clienteservice.domain.Cliente;
import br.com.axwel.clienteservice.usecase.BuscaCliente;
import br.com.axwel.clienteservice.usecase.CadastroCliente;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

@RestController
@RequestMapping("/cliente")
public class ClienteResource {

	private final BuscaCliente buscaCliente;

	private final CadastroCliente cadastroCliente;

	public ClienteResource(BuscaCliente buscaCliente, CadastroCliente cadastroCliente) {
		this.buscaCliente = buscaCliente;
		this.cadastroCliente = cadastroCliente;
	}

	@GetMapping
	@Operation(summary = "Busca uma lista paginada de clientes")
	public ResponseEntity<Page<Cliente>> buscar(@Parameter(description = "Página, tamanho e ordenação") Pageable pageable) {
		return ResponseEntity.ok(buscaCliente.buscar(pageable));
	}

	@GetMapping("/{id}")
	@Operation(summary = "Busca um cliente pelo id")
	@ApiResponses({
		@ApiResponse(responseCode = "200", description = "Cliente encontrado"),
		@ApiResponse(responseCode = "404", description = "Cliente não encontrado")
	})
	public ResponseEntity<Cliente> buscarPorId(@PathVariable String id) {
		return ResponseEntity.ok(buscaCliente.buscarPorId(id));
	}

	@GetMapping("/isCadastrado/{id}")
	@Operation(summary = "Informa se existe um cliente com o id informado (usado pelo serviço de vendas)")
	public ResponseEntity<Boolean> isCadastrado(@PathVariable String id) {
		return ResponseEntity.ok(buscaCliente.isCadastrado(id));
	}

	@GetMapping("/cpf/{cpf}")
	@Operation(summary = "Busca um cliente pelo CPF")
	public ResponseEntity<Cliente> buscarPorCpf(@PathVariable Long cpf) {
		return ResponseEntity.ok(buscaCliente.buscarPorCpf(cpf));
	}

	@PostMapping
	@Operation(summary = "Cadastra um cliente")
	public ResponseEntity<Cliente> cadastrar(@RequestBody @Valid Cliente cliente) {
		return ResponseEntity.status(HttpStatus.CREATED).body(cadastroCliente.cadastrar(cliente));
	}

	@PutMapping
	@Operation(summary = "Atualiza um cliente existente (o id é obrigatório)")
	public ResponseEntity<Cliente> atualizar(@RequestBody @Valid Cliente cliente) {
		return ResponseEntity.ok(cadastroCliente.atualizar(cliente));
	}

	@DeleteMapping("/{id}")
	@Operation(summary = "Remove um cliente pelo id")
	public ResponseEntity<Void> remover(@PathVariable String id) {
		cadastroCliente.remover(id);
		return ResponseEntity.noContent().build();
	}
}
