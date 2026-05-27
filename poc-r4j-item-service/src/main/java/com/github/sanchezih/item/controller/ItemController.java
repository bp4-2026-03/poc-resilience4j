package com.github.sanchezih.item.controller;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.github.sanchezih.item.dto.ItemResponse;

@RestController
@RequestMapping("/api/v1/items")
public class ItemController {

	private static final Logger logger = LoggerFactory.getLogger(ItemController.class);

	private final AtomicInteger retryCounter = new AtomicInteger();

	// Simula un recurso con capacidad limitada
	private final Semaphore semaphore = new Semaphore(2);

	/*----------------------------------------------------------------------------*/

	/**
	 * Log visual reutilizable para demos
	 */
	private String logRequest(String endpoint) {

		String requestId = UUID.randomUUID().toString();

		logger.info("");
		logger.info("=================================================");
		logger.info("ITEM SERVICE REQUEST RECEIVED");
		logger.info("ENDPOINT : {}", endpoint);
		logger.info("REQUEST ID : {}", requestId);
		logger.info("THREAD : {}", Thread.currentThread().getName());
		logger.info("TIME : {}", Instant.now());
		logger.info("=================================================");

		return requestId;
	}

	/*----------------------------------------------------------------------------*/

	/**
	 * Endpoint rapido y estable
	 * 
	 * @return
	 */
	@GetMapping("/ok")
	public ItemResponse getItemOk() {
		String requestId = logRequest("/ok");
		logger.info("Returning successful response");
		return ItemResponse.success("Item returned successfully", "/api/v1/items/ok", requestId);
	}

	/*----------------------------------------------------------------------------*/

	/**
	 * Endpoint utilizado para simular una falla inmediata del servicio.
	 * 
	 * Siempre lanza una excepcion de forma intencional para permitir probar
	 * patrones de resiliencia como Retry, Circuit Breaker, Fallback o manejo de
	 * errores entre microservicios.
	 * 
	 * @return
	 */
	@GetMapping("/fail")
	public ItemResponse failAlways() {
		String requestId = logRequest("/fail");
		RuntimeException ex = new RuntimeException("Forced failure");
		logger.error("FORCED FAILURE GENERATED [requestId={}]", requestId, ex);
		throw ex;
	}

	/*----------------------------------------------------------------------------*/

	/**
	 * Endpoint utilizado para simular un servicio inestable.
	 * 
	 * La operacion falla aleatoriamente en aproximadamente el 50% de las
	 * invocaciones, permitiendo probar mecanismos de resiliencia frente a errores
	 * intermitentes o transitorios.
	 * 
	 * @return
	 */
	@GetMapping("/unstable")
	public ItemResponse getUnstableItem() {
		String requestId = logRequest("/unstable");
		if (Math.random() < 0.5) {
			RuntimeException ex = new RuntimeException("Simulated unstable service failure");
			logger.error("UNSTABLE FAILURE GENERATED [requestId={}]", requestId, ex);
			throw ex;
		}
		logger.info("Unstable service succeeded");
		return ItemResponse.success("Unstable request succeeded", "/api/v1/items/unstable", requestId);
	}

	/*----------------------------------------------------------------------------*/

	/**
	 * Endpoint utilizado para simular una respuesta lenta del servicio.
	 * 
	 * Introduce una demora artificial de 5 segundos antes de responder, permitiendo
	 * probar patrones de resiliencia relacionados con latencia, Timeout,
	 * TimeLimiter o Bulkhead.
	 * 
	 * @return
	 * @throws InterruptedException
	 */
	@GetMapping("/slow")
	public ItemResponse getSlowItem() throws InterruptedException {
		String requestId = logRequest("/slow");
		logger.info("Processing slow request...");
		Thread.sleep(5000);
		logger.info("Slow request finished");
		return ItemResponse.success("Slow request processed after 5000 ms", "/api/v1/items/slow", requestId);
	}

	/*----------------------------------------------------------------------------*/

	/**
	 * Endpoint utilizado para simular una respuesta extremadamente lenta.
	 * 
	 * Introduce una demora artificial de 15 segundos antes de responder,
	 * permitiendo probar escenarios de timeout, saturación de recursos y
	 * comportamiento de patrones de resiliencia bajo alta latencia.
	 * 
	 * @return
	 * @throws InterruptedException
	 */
	@GetMapping("/very-slow")
	public ItemResponse getVerySlowItem() throws InterruptedException {
		String requestId = logRequest("/very-slow");
		logger.info("Processing very slow request...");
		Thread.sleep(15000);
		logger.info("Very slow request finished");
		return ItemResponse.success("Very slow request processed after 15000 ms", "/api/v1/items/very-slow", requestId);
	}

	/*----------------------------------------------------------------------------*/

	/**
	 * Endpoint utilizado para simular tiempos de respuesta variables.
	 * 
	 * Introduce una demora aleatoria entre 1 y 5 segundos antes de responder,
	 * permitiendo probar el comportamiento de la aplicación frente a latencias
	 * impredecibles y cargas variables.
	 * 
	 * @return
	 * @throws InterruptedException
	 */
	@GetMapping("/slow-random")
	public ItemResponse getSlowRandomItem() throws InterruptedException {
		String requestId = logRequest("/slow-random");
		int delay = 1000 + (int) (Math.random() * 4000);
		logger.info("Processing with random delay: {} ms", delay);
		Thread.sleep(delay);
		logger.info("Random slow request finished");
		return ItemResponse.success("Slow random request processed after " + delay + " ms", "/api/v1/items/slow-random",
				requestId);
	}

	/*----------------------------------------------------------------------------*/

	/**
	 * Endpoint utilizado para simular un servicio inestable con latencia variable.
	 * 
	 * Introduce una demora aleatoria entre 1 y 5 segundos y luego falla
	 * aleatoriamente en aproximadamente el 50% de las invocaciones.
	 * 
	 * Permite probar patrones de resiliencia frente a combinaciones de alta
	 * latencia y errores intermitentes.
	 * 
	 * @return
	 * @throws InterruptedException
	 */
	@GetMapping("/unstable-random")
	public ItemResponse getUnstableRandomItem() throws InterruptedException {
		String requestId = logRequest("/unstable-random");
		int delay = 1000 + (int) (Math.random() * 4000);
		logger.info("Processing unstable random request (delay={} ms)", delay);
		Thread.sleep(delay);
		if (Math.random() < 0.5) {
			RuntimeException ex = new RuntimeException("Simulated random failure after delay of " + delay + " ms");
			logger.error("UNSTABLE RANDOM FAILURE GENERATED [requestId={}]", requestId, ex);
			throw ex;
		}
		logger.info("Unstable random service succeeded");
		return ItemResponse.success("Unstable random request succeeded after " + delay + " ms",
				"/api/v1/items/unstable-random", requestId);
	}

	/*----------------------------------------------------------------------------*/

	/**
	 * Endpoint utilizado para simular fallas deterministicas periodicas.
	 * 
	 * El servicio falla intencionalmente cada tercera invocacion, permitiendo
	 * probar patrones de resiliencia y observar el comportamiento de mecanismos
	 * como Retry o Circuit Breaker ante errores repetitivos y predecibles.
	 * 
	 * @return
	 */
	@GetMapping("/fail-every-3")
	public ItemResponse failEveryThreeRequests() {
		String requestId = logRequest("/fail-every-3");
		int currentRequest = retryCounter.incrementAndGet();
		logger.info("Current request number: {}", currentRequest);
		if (currentRequest % 3 == 0) {
			RuntimeException ex = new RuntimeException("Failure triggered on request " + currentRequest);
			logger.error("DETERMINISTIC FAILURE GENERATED " + "ON REQUEST {} [requestId={}]", currentRequest, requestId,
					ex);
			throw ex;
		}
		logger.info("Request succeeded");
		return ItemResponse.success("Request succeeded on attempt " + currentRequest, "/api/v1/items/fail-every-3",
				requestId);
	}

	/*----------------------------------------------------------------------------*/

	/**
	 * Endpoint utilizado para simular un recurso con capacidad limitada.
	 * 
	 * El acceso al servicio esta restringido mediante un semaforo que limita la
	 * cantidad de solicitudes concurrentes, en este caso, 2. Cuando no hay
	 * capacidad disponible, la peticion falla inmediatamente.
	 * 
	 * Permite demostrar el comportamiento del patron Bulkhead basado en semaforos y
	 * la proteccion de recursos compartidos frente a saturacion.
	 * 
	 * @return
	 * @throws InterruptedException
	 */
	@GetMapping("/limited")
	public ItemResponse limitedResource() throws InterruptedException {
		String requestId = logRequest("/limited");
		if (!semaphore.tryAcquire()) {
			logger.warn("RESOURCE LIMIT REACHED [requestId={}]", requestId);
			throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "No capacity available");
		}
		try {
			logger.info("Resource acquired");
			Thread.sleep(5000);
			logger.info("Request processed with limited resource");
			return ItemResponse.success("Processed successfully with limited capacity", "/api/v1/items/limited",
					requestId);
		} finally {
			semaphore.release();
			logger.info("Resource released");
		}
	}

}