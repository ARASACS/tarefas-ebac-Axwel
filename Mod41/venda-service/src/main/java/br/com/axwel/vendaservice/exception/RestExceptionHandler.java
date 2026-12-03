package br.com.axwel.vendaservice.exception;

import static org.springframework.http.HttpStatus.BAD_GATEWAY;
import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.CONFLICT;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY;
import static org.springframework.http.HttpStatus.UNSUPPORTED_MEDIA_TYPE;

import java.util.stream.Collectors;

import javax.validation.ConstraintViolationException;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import br.com.axwel.vendaservice.errorhandling.ApiError;
import feign.FeignException;

/**
 * Converte as exceções da aplicação em respostas JSON padronizadas ({@link ApiError}).
 */
@Order(Ordered.HIGHEST_PRECEDENCE)
@ControllerAdvice
public class RestExceptionHandler extends ResponseEntityExceptionHandler {

	@Override
	protected ResponseEntity<Object> handleMissingServletRequestParameter(MissingServletRequestParameterException ex,
			HttpHeaders headers, HttpStatus status, WebRequest request) {
		return build(new ApiError(BAD_REQUEST, "Parâmetro obrigatório ausente: " + ex.getParameterName()));
	}

	@Override
	protected ResponseEntity<Object> handleHttpMediaTypeNotSupported(HttpMediaTypeNotSupportedException ex,
			HttpHeaders headers, HttpStatus status, WebRequest request) {
		String suportados = ex.getSupportedMediaTypes().stream().map(Object::toString).collect(Collectors.joining(", "));
		return build(new ApiError(UNSUPPORTED_MEDIA_TYPE,
				ex.getContentType() + " não é suportado. Tipos aceitos: " + suportados));
	}

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
			HttpHeaders headers, HttpStatus status, WebRequest request) {
		ApiError apiError = new ApiError(BAD_REQUEST, "Erro de validação");
		apiError.addValidationErrors(ex.getBindingResult().getFieldErrors());
		apiError.addValidationError(ex.getBindingResult().getGlobalErrors());
		return build(apiError);
	}

	@Override
	protected ResponseEntity<Object> handleBindException(BindException ex, HttpHeaders headers, HttpStatus status,
			WebRequest request) {
		ApiError apiError = new ApiError(BAD_REQUEST, "Erro de validação");
		apiError.addValidationErrors(ex.getBindingResult().getFieldErrors());
		return build(apiError);
	}

	@ExceptionHandler(ConstraintViolationException.class)
	protected ResponseEntity<Object> handleConstraintViolation(ConstraintViolationException ex) {
		ApiError apiError = new ApiError(BAD_REQUEST, "Erro de validação");
		apiError.addValidationErrors(ex.getConstraintViolations());
		return build(apiError);
	}

	@ExceptionHandler(EntityNotFoundException.class)
	protected ResponseEntity<Object> handleEntityNotFound(EntityNotFoundException ex) {
		return build(new ApiError(NOT_FOUND, ex.getMessage()));
	}

	@ExceptionHandler({ BadRequestException.class, IllegalArgumentException.class })
	protected ResponseEntity<Object> handleBadRequest(RuntimeException ex) {
		return build(new ApiError(BAD_REQUEST, ex.getMessage()));
	}

	@ExceptionHandler(UnsupportedOperationException.class)
	protected ResponseEntity<Object> handleUnsupportedOperation(UnsupportedOperationException ex) {
		return build(new ApiError(UNPROCESSABLE_ENTITY, ex.getMessage()));
	}

	@ExceptionHandler(DuplicateKeyException.class)
	protected ResponseEntity<Object> handleDuplicateKey(DuplicateKeyException ex) {
		return build(new ApiError(CONFLICT, "Já existe um registro com esses dados únicos", ex));
	}

	@ExceptionHandler(FeignException.class)
	protected ResponseEntity<Object> handleFeign(FeignException ex) {
		// erro ao chamar o cliente-service ou o produto-service (fora do ar, erro interno, etc.)
		return build(new ApiError(BAD_GATEWAY, "Falha ao consultar outro serviço", ex));
	}

	private ResponseEntity<Object> build(ApiError apiError) {
		return new ResponseEntity<>(apiError, apiError.getStatus());
	}
}
