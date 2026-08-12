package com.shop.ai.gateway.app.presentation.filters;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import com.shop.ai.gateway.app.domain.common.ApiResponse;
import com.shop.ai.gateway.app.domain.enums.Platform;

import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

@Component
public class PlatformFilter implements GlobalFilter, Ordered {
	private final ObjectMapper objectMapper = new ObjectMapper();

	@Override
	public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain){
		String platform = exchange.getRequest().getHeaders().getFirst("x-platform");

		if( platform == null || platform.isBlank()) return this.writeError(exchange, "El encabezado x-platform es obligatorio.");

		try {
			Platform.from(platform);
		} catch (IllegalArgumentException e) {
			return this.writeError(exchange, e.getMessage());
		}

		return chain.filter(exchange);

	}

	private Mono<Void> writeError(ServerWebExchange exchange, String message){
		ApiResponse<?> response = new ApiResponse<>(
			HttpStatus.BAD_REQUEST.value(),
			HttpStatus.BAD_REQUEST.name(),
			message,
			null
		);

		byte[] bytes;

		try {
			bytes = this.objectMapper.writeValueAsBytes(response);
		} catch (Exception e) {
			bytes = new byte[0];
		}

		exchange.getResponse().setStatusCode(HttpStatus.BAD_REQUEST);
		exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);

		return exchange.getResponse().writeWith(
			Mono.just(
				exchange.getResponse()
				.bufferFactory()
				.wrap(bytes)
			)
		);
	}

	@Override
	public int getOrder(){
		return -100;
	}
}
