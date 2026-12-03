package br.com.axwel.vendaservice.dto;

import java.time.Instant;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Dados para iniciar uma venda. Os produtos entram depois, um a um.
 */
@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor // necessário para o Jackson montar o objeto a partir do JSON
public class VendaDTO {

	@NotBlank
	@Size(min = 2, max = 10)
	private String codigo;

	@NotBlank
	private String clienteId;

	@Schema(description = "Opcional; se não for enviada, usa a data e hora atuais")
	private Instant dataVenda;
}
