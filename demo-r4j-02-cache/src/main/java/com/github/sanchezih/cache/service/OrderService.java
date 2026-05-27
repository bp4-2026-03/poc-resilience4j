package com.github.sanchezih.cache.service;

import java.time.Instant;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import com.github.sanchezih.cache.client.ItemClient;
import com.github.sanchezih.cache.dto.response.ItemResponse;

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
	 * La respuesta queda almacenada en cache para evitar llamadas repetidas al
	 * servicio remoto mientras el dato permanezca vigente.
	 * 
	 * Permite demostrar el funcionamiento del patron Cache y la reduccion de
	 * latencia mediante reutilizacion de respuestas previamente obtenidas.
	 * 
	 * @return respuesta del servicio de items
	 */
	@Cacheable("items")
	public ItemResponse processOrder() {

		logger.info("=================================");
		logger.info("CACHE MISS - CALLING ITEM SERVICE");
		logger.info("TIME: {}", Instant.now());
		logger.info("THREAD: {}", Thread.currentThread().getName());
		logger.info("=================================");

		return itemClient.callCacheableEndpoint();
	}
}