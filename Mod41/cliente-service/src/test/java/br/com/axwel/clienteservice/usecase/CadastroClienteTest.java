package br.com.axwel.clienteservice.usecase;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import br.com.axwel.clienteservice.domain.Cliente;
import br.com.axwel.clienteservice.exception.BadRequestException;
import br.com.axwel.clienteservice.exception.EntityNotFoundException;
import br.com.axwel.clienteservice.repository.IClienteRepository;

@ExtendWith(MockitoExtension.class)
class CadastroClienteTest {

	@Mock
	private IClienteRepository repository;

	@InjectMocks
	private CadastroCliente cadastroCliente;

	@Test
	void cadastrarIgnoraIdEnviadoPeloUsuario() {
		Cliente cliente = Cliente.builder().id("id-de-outro-cliente").nome("Maria").build();
		when(repository.insert(cliente)).thenReturn(cliente);

		cadastroCliente.cadastrar(cliente);

		assertNull(cliente.getId());
	}

	@Test
	void atualizarSemIdNaoCriaClienteNovo() {
		Cliente semId = Cliente.builder().nome("Maria").build();

		assertThrows(BadRequestException.class, () -> cadastroCliente.atualizar(semId));
		verify(repository, never()).save(any());
	}

	@Test
	void atualizarClienteInexistenteLanca404() {
		when(repository.existsById("99")).thenReturn(false);
		Cliente cliente = Cliente.builder().id("99").nome("Maria").build();

		assertThrows(EntityNotFoundException.class, () -> cadastroCliente.atualizar(cliente));
		verify(repository, never()).save(any());
	}

	@Test
	void removerClienteInexistenteLanca404() {
		when(repository.existsById("99")).thenReturn(false);

		assertThrows(EntityNotFoundException.class, () -> cadastroCliente.remover("99"));
		verify(repository, never()).deleteById(any());
	}
}
