package br.com.axwel.vendaservice.usecase;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import br.com.axwel.vendaservice.domain.Venda;
import br.com.axwel.vendaservice.exception.EntityNotFoundException;
import br.com.axwel.vendaservice.repository.IVendaRepository;

@Service
public class BuscaVenda {

	private final IVendaRepository vendaRepository;

	public BuscaVenda(IVendaRepository vendaRepository) {
		this.vendaRepository = vendaRepository;
	}

	public Page<Venda> buscar(Pageable pageable) {
		return vendaRepository.findAll(pageable);
	}

	public Venda buscarPorCodigo(String codigo) {
		return vendaRepository.findByCodigo(codigo)
				.orElseThrow(() -> new EntityNotFoundException(Venda.class, "codigo", codigo));
	}
}
