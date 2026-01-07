package com.planotech.plano.exception;

import java.util.HashMap;
import java.util.Map;

import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class MainException {

	@ExceptionHandler(BadRequestException.class)
	public ResponseEntity<?> handleBadRequestException(BadRequestException exception) {
		Map<String, Object> response = new HashMap<>();
		response.put("status", "fail");
		response.put("message", exception.getMessage());
		response.put("code", HttpStatus.BAD_REQUEST.value());
		return ResponseEntity.badRequest().body(response);
	}
	
	@ExceptionHandler(RuntimeException.class)
	public ResponseEntity<?> handleRunException(RuntimeException exception) {
		Map<String, Object> response = new HashMap<>();
		response.put("status", "fail");
		response.put("message", exception.getMessage());
		response.put("code", HttpStatus.INTERNAL_SERVER_ERROR.value());
		return ResponseEntity.internalServerError().body(response);
	}
	
	
}
