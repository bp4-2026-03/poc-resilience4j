package com.github.sanchezih.ratelimiter.service;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.github.sanchezih.ratelimiter.client.ItemClient;
import com.github.sanchezih.ratelimiter.dto.response.ItemResponse;

import io.github.resilience4j.ratelimiter.annotation.RateLimiter;

@Service
public class OrderService {

	private static final Logger logger = LoggerFactory.getLogger(OrderService.class);
	private final ItemClient itemClient;

	/*----------------------------------------------------------------------------*/

	public OrderService(ItemClient itemClient) {
		this.itemClient = itemClient;
	}

	/*----------------------------------------------------------------------------*/

	@RateLimiter(name = "itemServiceRateLimiter", fallbackMethod = "rateLimiterFallback")
	public ResponseEntity<ItemResponse> processOrder() {

		logger.info("=================================");
		logger.info("CALLING ITEM SERVICE");
		logger.info("TIME: {}", Instant.now());
		logger.info("THREAD: {}", Thread.currentThread().getName());
		logger.info("=================================");

		ItemResponse response = itemClient.callItemService();
		logger.info("ITEM SERVICE RESPONSE RECEIVED");
		return ResponseEntity.ok(response);
	}

	/*----------------------------------------------------------------------------*/

	public ResponseEntity<ItemResponse> rateLimiterFallback(Throwable ex) {

		logger.warn("=================================");
		logger.warn("RATE LIMITER FALLBACK EXECUTED");
		logger.warn("REASON: {}", ex.getClass().getSimpleName());
		logger.warn("MESSAGE: {}", ex.getMessage());
		logger.warn("TIME: {}", Instant.now());
		logger.warn("=================================");

		ItemResponse response = new ItemResponse();

		response.setStatus("FAILURE");
		response.setMessage("Rate limit exceeded - too many requests");
		response.setPath("/api/v1/orders");
		response.setTimestamp(Instant.now());

		return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(response);
	}
}