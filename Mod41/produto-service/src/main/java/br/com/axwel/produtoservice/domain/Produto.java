package br.com.axwel.produtoservice.domain;

import java.math.BigDecimal;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import javax.validation.constraints.Size;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Document(collection = "produto")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(name = "Produto", description = "Produto vendido na loja")
public class Produto {

	public enum Status {
		ATIVO, INATIVO
	}

	@Id
	@Schema(description = "Identificador único, gerado pelo banco")
	private String id;

	@NotBlank
	@Size(min = 2, max = 10)
	@Indexed(unique = true)
	@Schema(description = "Código do produto", minLength = 2, maxLength = 10)
	private String codigo;

	@NotBlank
	@Size(max = 50)
	private String nome;

	@NotBlank
	@Size(max = 50)
	private String descricao;

	// sem valor o serviço de vendas não consegue calcular o total
	@NotNull
	@Positive
	private BigDecimal valor;

	@Schema(description = "Definido pelo sistema: ATIVO ao cadastrar, INATIVO ao remover")
	private Status status;
}
