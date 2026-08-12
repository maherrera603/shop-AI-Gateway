package com.shop.ai.gateway.app.domain.common;


import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;


public class ApiResponseHelper {
	public static <T> ResponseEntity<ApiResponse<?>> success(String message, T data){
		return ResponseEntity.status(HttpStatus.OK).body(new ApiResponse<T>(200, "Ok", message, data));
	}


	public static <T> ResponseEntity<ApiResponse<?>> created(String message, T data){
		return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<T>(201, "Created", message, data));
	}


	public static <T> ResponseEntity<ApiResponse<?>> badRequest(String message){
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse<>(400, "Bad-Request", message, null));
	}

	public static <T> ResponseEntity<ApiResponse<?>> unAuthorized( String message){
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ApiResponse<>(401, "Unauthorized", message, null));
	}

	public static <T> ResponseEntity<ApiResponse<?>> forbidden( String message){
		return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ApiResponse<>(403, "Forbidden", message, null));
	}

	public static <T> ResponseEntity<ApiResponse<?>> notFount(String message) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ApiResponse<>(404, "Not-Found", message, null));
	}



	public static <T> ResponseEntity<ApiResponse<?>> internalServererror(String message){
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ApiResponse<>(500, "Internal-Server-Error", message, null));
	}
}
