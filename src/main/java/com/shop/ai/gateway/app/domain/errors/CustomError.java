package com.shop.ai.gateway.app.domain.errors;


public class CustomError extends RuntimeException {
	private final int code;
	private final String status;

	private CustomError( int code, String status, String message){
		super(message);
		this.code = code;
		this.status = status;
	}


	public static CustomError badRequest(String message){
		return new CustomError(400, "Bad-Request", message);
	}

	public static CustomError unauthorized(String message){
		return new CustomError(401, "Unauthroized", message);
	}

	public static CustomError forbidden(String message){
		return new CustomError(403, "Forbidden", message);
	}

	public static CustomError notFound( String message){
		return new CustomError(404, "Not-Found", message);
	}

	public static CustomError conflict( String message ){
		return new CustomError(409, "Conflict", message);
	}

	public static CustomError internalServerError(String message){
		return new CustomError(500, "Internal-Server-Error", message);
	}


	public int getCode(){
		return this.code;
	}

	public String getStatus(){
		return this.status;
	}
}
