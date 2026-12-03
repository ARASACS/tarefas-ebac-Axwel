package br.com.axwel.vendaservice.usecase;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.axwel.vendaservice.domain.Produto;
import br.com.axwel.vendaservice.domain.Venda;
import br.com.axwel.vendaservice.dto.VendaDTO;
import br.com.axwel.vendaservice.exception.BadRequestException;
import br.com.axwel.vendaservice.exception.EntityNotFoundException;
import br.com.axwel.vendaservice.repository.IVendaRepository;
import br.com.axwel.vendaservice.service.IClienteService;
import br.com.axwel.vendaservice.service.IProdutoService;
import feign.FeignException;

@ExtendWith(MockitoExtension.class)
class CadastroVendaTest {

	@Mock
	private IVendaRepository vendaRepository;

	@Mock
	private IProdutoService produtoService;

	@Mock
	private IClienteService clienteService;

	@InjectMocks
	private CadastroVenda cadastroVenda;

	@Test
	void naoIniciaVendaParaClienteInexistente() {
		// Este é o bug principal da versão anterior: faltava o "throw" e a venda era salva
		when(clienteService.isCadastrado("cliente-x")).thenReturn(false);
		VendaDTO dto = VendaDTO.builder().codigo("V001").clienteId("cliente-x").build();

		assertThrows(EntityNotFoundException.class, () -> cadastroVenda.iniciar(dto));
		verify(vendaRepository, never()).insert(any(Venda.class));
	}

	@Test
	void iniciaVendaParaClienteCadastrado() {
		when(clienteService.isCadastrado("cliente-1")).thenReturn(true);
		when(vendaRepository.insert(any(Venda.class))).thenAnswer(inv -> inv.getArgument(0));
		VendaDTO dto = VendaDTO.builder().codigo("V001").clienteId("cliente-1").build();

		Venda venda = cadastroVenda.iniciar(dto);

		assertEquals(Venda.Status.INICIADA, venda.getStatus());
		assertEquals("cliente-1", venda.getClienteId());
	}

	@Test
	void naoAdicionaProdutoInativo() {
		when(vendaRepository.findById("v1")).thenReturn(Optional.of(Venda.iniciar("V001", "cliente-1", null)));
		when(produtoService.buscarPorCodigo("CAM01")).thenReturn(
				Produto.builder().codigo("CAM01").valor(BigDecimal.TEN).status("INATIVO").build());

		assertThrows(BadRequestException.class, () -> cadastroVenda.adicionarProduto("v1", "CAM01", 1));
		verify(vendaRepository, never()).save(any());
	}

	@Test
	void produtoNaoEncontradoNoProdutoServiceViraErro404() {
		when(vendaRepository.findById("v1")).thenReturn(Optional.of(Venda.iniciar("V001", "cliente-1", null)));
		when(produtoService.buscarPorCodigo("XYZ")).thenThrow(mock(FeignException.NotFound.class));

		assertThrows(EntityNotFoundException.class, () -> cadastroVenda.adicionarProduto("v1", "XYZ", 1));
	}

	@Test
	void adicionaProdutoAtivoESalva() {
		when(vendaRepository.findById("v1")).thenReturn(Optional.of(Venda.iniciar("V001", "cliente-1", null)));
		when(produtoService.buscarPorCodigo("CAM01")).thenReturn(
				Produto.builder().codigo("CAM01").valor(new BigDecimal("50.00")).status("ATIVO").build());
		when(vendaRepository.save(any(Venda.class))).thenAnswer(inv -> inv.getArgument(0));

		Venda venda = cadastroVenda.adicionarProduto("v1", "CAM01", 2);

		assertEquals(new BigDecimal("100.00"), venda.getValorTotal());
	}
}
