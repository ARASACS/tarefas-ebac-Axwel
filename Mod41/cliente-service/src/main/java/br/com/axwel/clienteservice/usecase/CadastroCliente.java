package br.com.axwel.clienteservice.usecase;

import org.springframework.stereotype.Service;

import br.com.axwel.clienteservice.domain.Cliente;
import br.com.axwel.clienteservice.exception.BadRequestException;
import br.com.axwel.clienteservice.exception.EntityNotFoundException;
import br.com.axwel.clienteservice.repository.IClienteRepository;

@Service
public class CadastroCliente {

	private final IClienteRepository clienteRepository;

	public CadastroCliente(IClienteRepository clienteRepository) {
		this.clienteRepository = clienteRepository;
	}

	public Cliente cadastrar(Cliente cliente) {
		// o id é gerado pelo Mongo; ignorar um id enviado evita sobrescrever outro cliente
		cliente.setId(null);
		return clienteRepository.insert(cliente);
	}

	public Cliente atualizar(Cliente cliente) {
		// sem essa checagem, um PUT sem id (ou com id inexistente) criaria um cliente novo
		if (cliente.getId() == null) {
			throw new BadRequestException("Informe o id do cliente que será atualizado");
		}
		garantirQueExiste(cliente.getId());
		return clienteRepository.save(cliente);
	}

	public void remover(String id) {
		garantirQueExiste(id);
		clienteRepository.deleteById(id);
	}

	private void garantirQueExiste(String id) {
		if (!clienteRepository.existsById(id)) {
			throw new EntityNotFoundException(Cliente.class, "id", id);
		}
	}
}
