package com.shop.ai.gateway.app.presentation.exceptions;


import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.shop.ai.gateway.app.domain.common.ApiResponse;
import com.shop.ai.gateway.app.domain.errors.CustomError;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiResponse<?>> handleException(Exception ex){
		ex.printStackTrace();

		return ResponseEntity.internalServerError().body(new ApiResponse<>(500, "Internal-Server-Error", ex.getMessage(), null));
	}

	@ExceptionHandler(CustomError.class)
	public ResponseEntity<ApiResponse<?>> handleCustomErrors(CustomError customError){
		return ResponseEntity.status(customError.getCode())
			.body(new ApiResponse<>(customError.getCode(), customError.getStatus(), customError.getMessage(), null));
	}

}
