package com.example.circuitbreaker.service;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.circuitbreaker.client.ItemClient;
import com.example.circuitbreaker.dto.response.ItemResponse;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

@Service
public class OrderService {

	private static final Logger logger = LoggerFactory.getLogger(OrderService.class);
	private final ItemClient itemClient;

	/*----------------------------------------------------------------------------*/

	public OrderService(ItemClient itemClient) {
		this.itemClient = itemClient;
	}

	/*----------------------------------------------------------------------------*/

	@CircuitBreaker(name = "itemServiceCircuitBreaker", fallbackMethod = "fallback")
	public ResponseEntity<ItemResponse> processOrder() {

		logger.info("=================================");
		logger.info("CALLING ITEM SERVICE");
		logger.info("TIME: {}", Instant.now());
		logger.info("THREAD: {}", Thread.currentThread().getName());
		logger.info("=================================");

		ItemResponse response = itemClient.callUnstableEndpoint();
		logger.info("ITEM SERVICE RESPONSE SUCCESS");
		return ResponseEntity.ok(response);
	}

	/*----------------------------------------------------------------------------*/

	public ResponseEntity<ItemResponse> fallback(Throwable ex) {

		logger.warn("#################################");
		logger.warn("CIRCUIT BREAKER FALLBACK");
		logger.warn("MESSAGE: {}", ex.getMessage());
		logger.warn("#################################");

		ItemResponse response = new ItemResponse();

		response.setStatus("FAILURE");
		response.setMessage("Circuit breaker activated - item service unavailable");
		response.setPath("/api/v1/orders");
		response.setTimestamp(Instant.now());

		return ResponseEntity.status(503).body(response);
	}
}