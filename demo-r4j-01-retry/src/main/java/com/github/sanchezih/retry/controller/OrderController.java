package com.github.sanchezih.retry.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.sanchezih.retry.dto.response.ItemResponse;
import com.github.sanchezih.retry.service.OrderService;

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
