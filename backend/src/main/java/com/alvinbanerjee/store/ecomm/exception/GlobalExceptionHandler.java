package com.alvinbanerjee.store.ecomm.exception;

import com.alvinbanerjee.store.ecomm.model.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(CategoryNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleCategoryNotFound(CategoryNotFoundException ex) {
		return buildResponse(HttpStatus.NOT_FOUND, "Category not found", List.of(ex.getMessage()));
	}

	@ExceptionHandler(CategoryNameAlreadyExistsException.class)
	public ResponseEntity<ErrorResponse> handleCategoryNameAlreadyExists(CategoryNameAlreadyExistsException ex) {
		return buildResponse(HttpStatus.CONFLICT, "Category name already exists", List.of(ex.getMessage()));
	}

	@ExceptionHandler(NoResourceFoundException.class)
	public ResponseEntity<ErrorResponse> handleNoResourceFound(NoResourceFoundException ex) {
		String detail = "No resource found for " + ex.getHttpMethod() + " " + ex.getResourcePath();
		return buildResponse(HttpStatus.NOT_FOUND, "No resource found", List.of(detail));
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex) {
		List<String> details = ex.getBindingResult().getFieldErrors().stream()
				.map(fieldError -> fieldError.getField() + ": " + fieldError.getDefaultMessage())
				.toList();
		return buildResponse(HttpStatus.BAD_REQUEST, "Validation failed", details);
	}

	private ResponseEntity<ErrorResponse> buildResponse(HttpStatus status, String message, List<String> details) {
		ErrorResponse error = ErrorResponse.builder()
				.status(status.value())
				.message(message)
				.details(details)
				.build();
		return new ResponseEntity<>(error, status);
	}

}
