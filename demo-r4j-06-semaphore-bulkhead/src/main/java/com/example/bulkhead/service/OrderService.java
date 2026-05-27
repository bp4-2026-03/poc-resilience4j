package com.example.bulkhead.service;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.example.bulkhead.client.ItemClient;
import com.example.bulkhead.dto.response.ItemResponse;

import io.github.resilience4j.bulkhead.annotation.Bulkhead;

@Service
public class OrderService {

	private static final Logger logger = LoggerFactory.getLogger(OrderService.class);
	private final ItemClient itemClient;

	/*----------------------------------------------------------------------------*/

	public OrderService(ItemClient itemClient) {
		this.itemClient = itemClient;
	}

	/*----------------------------------------------------------------------------*/

	/**
	 * Demo Semaphore Bulkhead.
	 *
	 * Limita la cantidad de llamadas concurrentes permitidas hacia el item-service.
	 *
	 * Si se supera el limite:
	 *
	 * - nuevas requests son rechazadas inmediatamente
	 *
	 * - se ejecuta el fallback
	 */
	@Bulkhead(name = "itemServiceBulkhead", fallbackMethod = "bulkheadFallback")
	public ItemResponse processOrder() {

		logger.info("=================================");
		logger.info("PROCESSING ORDER");
		logger.info("TIME: {}", Instant.now());
		logger.info("THREAD: {}", Thread.currentThread().getName());
		logger.info("=================================");

		ItemResponse response = itemClient.callLimitedEndpoint();
		logger.info("ORDER FINISHED");
		return response;
	}

	/*----------------------------------------------------------------------------*/

	/**
	 * Fallback ejecutado cuando el bulkhead rechaza nuevas llamadas por exceso de
	 * concurrencia.
	 */
	public ItemResponse bulkheadFallback(Throwable ex) {

		logger.warn("#################################");
		logger.warn("SEMAPHORE BULKHEAD ACTIVATED");
		logger.warn("EXCEPTION: {}", ex.getClass().getSimpleName());
		logger.warn("MESSAGE: {}", ex.getMessage());
		logger.warn("THREAD: {}", Thread.currentThread().getName());
		logger.warn("TIME: {}", Instant.now());
		logger.warn("#################################");

		ItemResponse response = new ItemResponse();

		response.setStatus("FAILURE");
		response.setMessage("Semaphore bulkhead limit reached");
		response.setPath("/api/v1/orders");
		response.setTimestamp(Instant.now());

		return response;
	}
}