package com.github.sanchezih.cache.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.github.sanchezih.cache.dto.response.ItemResponse;

@Component
public class ItemClient {

	private final RestTemplate restTemplate;

	/*----------------------------------------------------------------------------*/

	public ItemClient(RestTemplate restTemplate) {
		this.restTemplate = restTemplate;
	}

	/*----------------------------------------------------------------------------*/

	public ItemResponse callCacheableEndpoint() {
		return restTemplate.getForObject("http://localhost:8081/api/v1/items/slow", ItemResponse.class);
	}
}