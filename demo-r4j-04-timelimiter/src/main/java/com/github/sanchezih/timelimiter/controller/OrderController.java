package com.github.sanchezih.timelimiter.controller;

import java.util.concurrent.CompletableFuture;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import com.github.sanchezih.timelimiter.dto.response.ItemResponse;
import com.github.sanchezih.timelimiter.service.OrderService;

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
		return orderService.processOrder();
	}
}