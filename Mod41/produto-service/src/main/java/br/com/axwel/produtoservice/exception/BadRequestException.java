package br.com.axwel.produtoservice.exception;

/**
 * Lançada quando a requisição é inválida por regra de negócio. Vira HTTP 400 no {@link RestExceptionHandler}.
 */
public class BadRequestException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public BadRequestException(String message) {
		super(message);
	}
}
