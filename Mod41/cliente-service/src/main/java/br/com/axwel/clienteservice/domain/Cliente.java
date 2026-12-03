package br.com.axwel.clienteservice.domain;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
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

@Document(collection = "cliente")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(name = "Cliente", description = "Cliente da loja")
public class Cliente {

	@Id
	@Schema(description = "Identificador único, gerado pelo banco")
	private String id;

	@NotBlank
	@Size(max = 50)
	@Schema(description = "Nome", maxLength = 50)
	private String nome;

	@NotNull
	@Indexed(unique = true)
	@Schema(description = "CPF (somente números)")
	private Long cpf;

	@NotNull
	@Schema(description = "Telefone (somente números)")
	private Long tel;

	@NotBlank
	@Email
	@Size(max = 50)
	@Indexed(unique = true)
	@Schema(description = "E-mail", maxLength = 50)
	private String email;

	@NotBlank
	@Size(max = 50)
	@Schema(description = "Endereço", maxLength = 50)
	private String end;

	@NotNull
	@Schema(description = "Número residencial")
	private Integer numero;

	@NotBlank
	@Size(max = 50)
	@Schema(description = "Cidade", maxLength = 50)
	private String cidade;

	@NotBlank
	@Size(max = 50)
	@Schema(description = "Estado", maxLength = 50)
	private String estado;
}
