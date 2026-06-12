package com.ezeeinfo.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {
	@ExceptionHandler(NamespaceNotFoundException.class)
	public ResponseEntity<String> handleNamespaceNotFound(NamespaceNotFoundException e) {
		return ResponseEntity.status(HttpStatus.OK).body(e.getMessage());
	}

	@ExceptionHandler(UserNotFoundException.class)
	public ResponseEntity<String> handleUserNotFound(UserNotFoundException e) {
		return ResponseEntity.status(HttpStatus.OK).body(e.getMessage());
	}

	@ExceptionHandler(EmailAlreadyExistsException.class)
	public ResponseEntity<String> handleEmailAlreadyExists(EmailAlreadyExistsException e) {
		return ResponseEntity.status(HttpStatus.OK).body(e.getMessage());
	}

	@ExceptionHandler(MobileNumberAlreadyExistsException.class)
	public ResponseEntity<String> handleMobileNumberAlreadyExists(MobileNumberAlreadyExistsException e) {
		return ResponseEntity.status(HttpStatus.OK).body(e.getMessage());
	}

	@ExceptionHandler(NamespaceAlreadyExistsException.class)
	public ResponseEntity<String> handleNamespaceAlreadyExists(NamespaceAlreadyExistsException e) {
		return ResponseEntity.status(HttpStatus.OK).body(e.getMessage());
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<String> handleJsonParseException(HttpMessageNotReadableException e) {

		return ResponseEntity.status(HttpStatus.OK).body(e.getMessage());
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<String> handleException(Exception e) {
		return ResponseEntity.status(HttpStatus.OK).body(e.getMessage());
	}

}
