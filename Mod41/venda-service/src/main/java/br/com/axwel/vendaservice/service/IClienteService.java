package br.com.axwel.vendaservice.service;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * Cliente HTTP (Feign) do cliente-service. Substitui o RestTemplate + RestUtils + RestRequest,
 * deixando as duas integrações do serviço de vendas no mesmo padrão.
 */
@FeignClient(name = "cliente-service", url = "${application.clienteService.url:http://localhost:8081}")
public interface IClienteService {

	@GetMapping("/cliente/isCadastrado/{id}")
	Boolean isCadastrado(@PathVariable("id") String id);
}
