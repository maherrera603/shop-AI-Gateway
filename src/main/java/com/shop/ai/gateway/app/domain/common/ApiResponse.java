package com.shop.ai.gateway.app.domain.common;

import com.fasterxml.jackson.annotation.JsonInclude;



@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T> (int code, String status, String message, T data){}
