package br.com.axwel.clienteservice.usecase;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import br.com.axwel.clienteservice.domain.Cliente;
import br.com.axwel.clienteservice.exception.EntityNotFoundException;
import br.com.axwel.clienteservice.repository.IClienteRepository;

@Service
public class BuscaCliente {

	private final IClienteRepository clienteRepository;

	public BuscaCliente(IClienteRepository clienteRepository) {
		this.clienteRepository = clienteRepository;
	}

	public Page<Cliente> buscar(Pageable pageable) {
		return clienteRepository.findAll(pageable);
	}

	public Cliente buscarPorId(String id) {
		return clienteRepository.findById(id)
				.orElseThrow(() -> new EntityNotFoundException(Cliente.class, "id", id));
	}

	public boolean isCadastrado(String id) {
		return clienteRepository.existsById(id);
	}

	public Cliente buscarPorCpf(Long cpf) {
		return clienteRepository.findByCpf(cpf)
				.orElseThrow(() -> new EntityNotFoundException(Cliente.class, "cpf", String.valueOf(cpf)));
	}
}
