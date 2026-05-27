package com.github.sanchezih.retry.client;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import com.github.sanchezih.retry.dto.response.ItemResponse;

@Component
public class ItemClient {

	private final RestTemplate restTemplate;

	/*----------------------------------------------------------------------------*/

	public ItemClient(RestTemplate restTemplate) {
		this.restTemplate = restTemplate;
	}

	/*----------------------------------------------------------------------------*/

	public ItemResponse callItemService() {
		return restTemplate.getForObject("http://localhost:8081/api/v1/items/unstable", ItemResponse.class);
	}
}