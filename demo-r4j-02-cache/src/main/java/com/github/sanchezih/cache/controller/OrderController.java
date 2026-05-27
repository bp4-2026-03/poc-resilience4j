package com.github.sanchezih.cache.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.sanchezih.cache.dto.response.ItemResponse;
import com.github.sanchezih.cache.service.OrderService;

@RestController
public class OrderController {

	private final OrderService orderService;

	/*----------------------------------------------------------------------------*/

	public OrderController(OrderService orderService) {
		this.orderService = orderService;
	}

	/*----------------------------------------------------------------------------*/

	@PostMapping("/api/v1/orders")
	public ResponseEntity<ItemResponse> createOrder() {

		ItemResponse response = orderService.processOrder();

		return ResponseEntity.ok(response);
	}
}