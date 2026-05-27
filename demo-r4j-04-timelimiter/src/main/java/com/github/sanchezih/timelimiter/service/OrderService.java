package com.github.sanchezih.timelimiter.service;

import java.time.Instant;
import java.util.concurrent.CompletableFuture;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.github.sanchezih.timelimiter.client.ItemClient;
import com.github.sanchezih.timelimiter.dto.response.ItemResponse;

import io.github.resilience4j.timelimiter.annotation.TimeLimiter;

@Service
public class OrderService {

	private static final Logger logger = LoggerFactory.getLogger(OrderService.class);
	private final ItemClient itemClient;

	/*----------------------------------------------------------------------------*/

	public OrderService(ItemClient itemClient) {
		this.itemClient = itemClient;
	}

	/*----------------------------------------------------------------------------*/

	@TimeLimiter(name = "itemServiceTimeLimiter", fallbackMethod = "timeoutFallback")
	public CompletableFuture<ResponseEntity<ItemResponse>> processOrder() {

		logger.info("=================================");
		logger.info("CALLING SLOW ITEM SERVICE");
		logger.info("TIME: {}", Instant.now());
		logger.info("THREAD: {}", Thread.currentThread().getName());
		logger.info("=================================");

		return CompletableFuture.supplyAsync(() -> {
			ItemResponse response = itemClient.callSlowEndpoint();
			logger.info("ITEM SERVICE RESPONSE RECEIVED");
			return ResponseEntity.ok(response);
		});
	}

	/*----------------------------------------------------------------------------*/

	public CompletableFuture<ResponseEntity<ItemResponse>> timeoutFallback(Throwable ex) {

		logger.error("=================================");
		logger.error("TIME LIMITER FALLBACK EXECUTED");
		logger.error("REASON: {}", ex.getClass().getSimpleName());
		logger.error("MESSAGE: {}", ex.getMessage());
		logger.error("TIME: {}", Instant.now());
		logger.error("THREAD: {}", Thread.currentThread().getName());
		logger.error("=================================");

		ItemResponse response = new ItemResponse();

		response.setStatus("FAILURE");
		response.setMessage("Timeout exceeded");
		response.setPath("/api/v1/orders");
		response.setTimestamp(Instant.now());

		return CompletableFuture.completedFuture(ResponseEntity.status(408).body(response));
	}
}