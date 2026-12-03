package br.com.axwel.vendaservice.usecase;

import org.springframework.stereotype.Service;

import br.com.axwel.vendaservice.domain.Produto;
import br.com.axwel.vendaservice.domain.Venda;
import br.com.axwel.vendaservice.dto.VendaDTO;
import br.com.axwel.vendaservice.exception.BadRequestException;
import br.com.axwel.vendaservice.exception.EntityNotFoundException;
import br.com.axwel.vendaservice.repository.IVendaRepository;
import br.com.axwel.vendaservice.service.IClienteService;
import br.com.axwel.vendaservice.service.IProdutoService;
import feign.FeignException;

@Service
public class CadastroVenda {

	private final IVendaRepository vendaRepository;

	private final IProdutoService produtoService;

	private final IClienteService clienteService;

	public CadastroVenda(IVendaRepository vendaRepository, IProdutoService produtoService,
			IClienteService clienteService) {
		this.vendaRepository = vendaRepository;
		this.produtoService = produtoService;
		this.clienteService = clienteService;
	}

	public Venda iniciar(VendaDTO dto) {
		validarCliente(dto.getClienteId());
		Venda venda = Venda.iniciar(dto.getCodigo(), dto.getClienteId(), dto.getDataVenda());
		return vendaRepository.insert(venda);
	}

	public Venda adicionarProduto(String id, String codigoProduto, int quantidade) {
		Venda venda = buscarVenda(id);
		Produto produto = buscarProduto(codigoProduto);
		if (!produto.isAtivo()) {
			throw new BadRequestException("O produto " + codigoProduto + " está inativo e não pode ser vendido");
		}
		venda.adicionarProduto(produto, quantidade);
		return vendaRepository.save(venda);
	}

	public Venda removerProduto(String id, String codigoProduto, int quantidade) {
		Venda venda = buscarVenda(id);
		venda.removerProduto(codigoProduto, quantidade);
		return vendaRepository.save(venda);
	}

	public Venda finalizar(String id) {
		Venda venda = buscarVenda(id);
		venda.finalizar();
		return vendaRepository.save(venda);
	}

	public Venda cancelar(String id) {
		Venda venda = buscarVenda(id);
		venda.cancelar();
		return vendaRepository.save(venda);
	}

	private void validarCliente(String clienteId) {
		// Antes a exceção era criada mas não lançada (faltava o throw), então vendas
		// eram abertas para clientes que não existem.
		if (!Boolean.TRUE.equals(clienteService.isCadastrado(clienteId))) {
			throw new EntityNotFoundException("Cliente", "id", clienteId);
		}
	}

	private Venda buscarVenda(String id) {
		return vendaRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException("Venda", "id", id));
	}

	private Produto buscarProduto(String codigoProduto) {
		try {
			return produtoService.buscarPorCodigo(codigoProduto);
		} catch (FeignException.NotFound e) {
			throw new EntityNotFoundException("Produto", "codigo", codigoProduto);
		}
	}
}
