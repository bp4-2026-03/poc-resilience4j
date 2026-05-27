package com.example.bulkhead.service;

import java.time.Instant;
import java.util.concurrent.CompletableFuture;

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
	 * Demo ThreadPoolBulkhead.
	 *
	 * Resilience4j ejecuta esta operacion utilizando un pool de threads aislado.
	 *
	 * Si el pool y la cola se saturan:
	 *
	 * - nuevas requests son rechazadas
	 *
	 * - se ejecuta el fallback
	 */
	@Bulkhead(name = "itemServiceBulkhead", type = Bulkhead.Type.THREADPOOL, fallbackMethod = "bulkheadFallback")
	public CompletableFuture<ItemResponse> processOrder() {

		logger.info("=================================");
		logger.info("PROCESSING ORDER");
		logger.info("TIME: {}", Instant.now());
		logger.info("CALLER THREAD: {}", Thread.currentThread().getName());
		logger.info("=================================");

		return CompletableFuture.supplyAsync(() -> {

			logger.info("---------------------------------");
			logger.info("ASYNC TASK EXECUTION");
			logger.info("WORKER THREAD: {}", Thread.currentThread().getName());
			logger.info("TIME: {}", Instant.now());
			logger.info("---------------------------------");

			ItemResponse response = itemClient.callSlowEndpoint();
			logger.info("ORDER FINISHED");
			return response;
		});
	}

	/*----------------------------------------------------------------------------*/

	/**
	 * Fallback ejecutado cuando el ThreadPoolBulkhead rechaza nuevas tareas por
	 * saturacion del pool o de la cola de espera.
	 */
	public CompletableFuture<ItemResponse> bulkheadFallback(Throwable ex) {

		logger.warn("#################################");
		logger.warn("THREAD POOL BULKHEAD ACTIVATED");
		logger.warn("EXCEPTION: {}", ex.getClass().getSimpleName());
		logger.warn("MESSAGE: {}", ex.getMessage());
		logger.warn("THREAD: {}", Thread.currentThread().getName());
		logger.warn("TIME: {}", Instant.now());
		logger.warn("#################################");

		ItemResponse response = new ItemResponse();

		response.setStatus("FAILURE");
		response.setMessage("Thread pool bulkhead limit reached");
		response.setPath("/api/v1/orders");
		response.setTimestamp(Instant.now());

		return CompletableFuture.completedFuture(response);
	}
}