package br.com.axwel.vendaservice.exception;

/**
 * Lançada quando um registro procurado não existe. Vira HTTP 404 no {@link RestExceptionHandler}.
 */
public class EntityNotFoundException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public EntityNotFoundException(Class<?> entidade, String campo, String valor) {
		this(entidade.getSimpleName(), campo, valor);
	}

	public EntityNotFoundException(String entidade, String campo, String valor) {
		super(entidade + " não encontrado(a) para " + campo + "=" + valor);
	}
}
