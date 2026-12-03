package br.com.axwel.vendaservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenAPIConfig {

	@Bean
	public OpenAPI customOpenAPI(@Value("${application-version:1.0}") String appVersion) {
		return new OpenAPI()
				.info(new Info()
						.title("Serviço de vendas")
						.version(appVersion)
						.description("Abertura, itens, fechamento e cancelamento de vendas")
						.contact(new Contact().name("Axwel")));
	}
}
