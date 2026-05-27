package com.github.sanchezih.item.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ResponseStatusException;

import com.github.sanchezih.item.dto.ItemResponse;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ItemResponse> handleException(Exception ex, HttpServletRequest request) {

		HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;

		// Si la excepcion ya posee un status HTTP explicito, reutilizarlo en lugar de
		// devolver siempre 500.
		if (ex instanceof ResponseStatusException rse) {
			status = (HttpStatus) rse.getStatusCode();
		}

		ItemResponse response = ItemResponse.failure(ex.getMessage(), request.getRequestURI(), null);

		return ResponseEntity.status(status).body(response);
	}
}