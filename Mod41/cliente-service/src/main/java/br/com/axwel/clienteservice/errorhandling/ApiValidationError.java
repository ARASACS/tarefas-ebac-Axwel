package br.com.axwel.clienteservice.errorhandling;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Detalhe de um campo que falhou na validação.
 */
@Getter
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiValidationError {

	private final String object;
	private final String field;
	private final Object rejectedValue;
	private final String message;

	public ApiValidationError(String object, String message) {
		this(object, null, null, message);
	}
}
