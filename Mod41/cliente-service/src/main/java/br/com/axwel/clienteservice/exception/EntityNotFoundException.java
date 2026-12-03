package br.com.axwel.clienteservice.exception;

/**
 * Lançada quando um registro procurado não existe. Vira HTTP 404 no {@link RestExceptionHandler}.
 */
public class EntityNotFoundException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public EntityNotFoundException(Class<?> entidade, String campo, String valor) {
		super(entidade.getSimpleName() + " não encontrado(a) para " + campo + "=" + valor);
	}
}
