package com.example.bulkhead.controller;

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
	public ResponseEntity<ItemResponse> createOrder() {

		ItemResponse response = orderService.processOrder();

		if ("FAILURE".equals(response.getStatus())) {
			return ResponseEntity.status(429).body(response);
		}

		return ResponseEntity.ok(response);
	}
}