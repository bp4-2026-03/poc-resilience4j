package com.github.sanchezih.retry.service;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.github.sanchezih.retry.client.ItemClient;
import com.github.sanchezih.retry.dto.response.ItemResponse;

import io.github.resilience4j.retry.annotation.Retry;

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
	 * Procesa una orden consumiendo el servicio de items.
	 * 
	 * El metodo utiliza el patron Retry para reintentar automaticamente llamadas
	 * fallidas al servicio remoto ante errores transitorios.
	 * 
	 * @return respuesta del servicio de items
	 */
	@Retry(name = "itemServiceRetry", fallbackMethod = "fallbackRetry")
	public ItemResponse processOrder() {

		logger.info("=================================");
		logger.info("CALLING ITEM SERVICE");
		logger.info("TIME: {}", Instant.now());
		logger.info("THREAD: {}", Thread.currentThread().getName());
		logger.info("=================================");

		ItemResponse response = itemClient.callItemService();
		logger.info("ITEM SERVICE RESPONSE RECEIVED");
		return response;
	}

	/*----------------------------------------------------------------------------*/

	/**
	 * Metodo ejecutado cuando todos los reintentos fallan.
	 * 
	 * Permite registrar informacion del error y devolver una respuesta controlada
	 * al consumidor.
	 * 
	 * @param ex excepcion original
	 * @return nunca retorna, lanza excepcion HTTP
	 */
	public ItemResponse fallbackRetry(Exception ex) {

		logger.error("=================================");
		logger.error("FALLBACK EXECUTED");
		logger.error("REASON: {}", ex.getMessage());
		logger.error("TIME: {}", Instant.now());
		logger.error("=================================");

		throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Item service unavailable after retries");
	}
}