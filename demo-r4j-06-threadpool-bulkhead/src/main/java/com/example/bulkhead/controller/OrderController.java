package com.example.bulkhead.controller;

import java.util.concurrent.CompletableFuture;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.bulkhead.dto.response.ItemResponse;
import com.example.bulkhead.service.OrderService;

@RestController
public class OrderController {

	private final OrderService orderService;

	/*----------------------------------------------------------------------------*/

	public OrderController(OrderService orderService) {
		this.orderService = orderService;
	}

	/*----------------------------------------------------------------------------*/

	@PostMapping("/api/v1/orders")
	public CompletableFuture<ResponseEntity<ItemResponse>> createOrder() {

		return orderService.processOrder().thenApply(response -> {

			if ("FAILURE".equals(response.getStatus())) {
				return ResponseEntity.status(429).body(response);
			}

			return ResponseEntity.ok(response);
		});
	}
}