package com.example.circuitbreaker.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.example.circuitbreaker.dto.response.ItemResponse;

@Component
public class ItemClient {

	private final RestTemplate restTemplate;

	/*----------------------------------------------------------------------------*/

	public ItemClient(RestTemplate restTemplate) {
		this.restTemplate = restTemplate;
	}

	/*----------------------------------------------------------------------------*/

	public ItemResponse callUnstableEndpoint() {
		return restTemplate.getForObject("http://localhost:8081/api/v1/items/unstable", ItemResponse.class);
	}

}