package br.com.axwel.produtoservice.errorhandling;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import javax.validation.ConstraintViolation;

import org.springframework.http.HttpStatus;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Getter;

/**
 * Corpo padrão das respostas de erro da API.
 */
@Getter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiError {

	private final HttpStatus status;

	// HH = formato 24h (com hh, 15:00 aparecia como 03:00)
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy HH:mm:ss")
	private final LocalDateTime timestamp = LocalDateTime.now();

	private final String message;

	private String debugMessage;

	private List<ApiValidationError> subErrors;

	public ApiError(HttpStatus status, String message) {
		this.status = status;
		this.message = message;
	}

	public ApiError(HttpStatus status, String message, Throwable ex) {
		this(status, message);
		this.debugMessage = ex.getLocalizedMessage();
	}

	public void addValidationErrors(List<FieldError> fieldErrors) {
		fieldErrors.forEach(e -> addSubError(
				new ApiValidationError(e.getObjectName(), e.getField(), e.getRejectedValue(), e.getDefaultMessage())));
	}

	public void addValidationError(List<ObjectError> globalErrors) {
		globalErrors.forEach(e -> addSubError(new ApiValidationError(e.getObjectName(), e.getDefaultMessage())));
	}

	public void addValidationErrors(Set<ConstraintViolation<?>> violations) {
		violations.forEach(cv -> addSubError(new ApiValidationError(cv.getRootBeanClass().getSimpleName(),
				cv.getPropertyPath().toString(), cv.getInvalidValue(), cv.getMessage())));
	}

	private void addSubError(ApiValidationError subError) {
		if (subErrors == null) {
			subErrors = new ArrayList<>();
		}
		subErrors.add(subError);
	}
}
