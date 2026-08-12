package com.shop.ai.gateway.app.domain.enums;

import com.shop.ai.gateway.app.domain.errors.CustomError;

public enum Platform {
	WEB,
	MOBILE;


	public static Platform from(String value){
		try {
			return Platform.valueOf(value);
		} catch (Exception e) {
			throw CustomError.badRequest("La plataforma especifica no es valida");
		}
	}
}
