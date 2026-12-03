package br.com.axwel.vendaservice.service;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import br.com.axwel.vendaservice.domain.Produto;

/**
 * Cliente HTTP (Feign) do produto-service.
 */
@FeignClient(name = "produto-service", url = "${application.produtoService.url:http://localhost:8082}")
public interface IProdutoService {

	// O código faz parte do caminho (/produto/{codigo}), por isso é @PathVariable e não @RequestParam
	@GetMapping("/produto/{codigo}")
	Produto buscarPorCodigo(@PathVariable("codigo") String codigo);
}
