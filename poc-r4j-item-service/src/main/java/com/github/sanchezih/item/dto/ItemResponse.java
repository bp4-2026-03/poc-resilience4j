package com.github.sanchezih.item.dto;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class ItemResponse {

	private String status;
	private String message;
	private String path;
	private String requestId;
	private Instant timestamp;

	public static ItemResponse success(String message, String path, String requestId) {
		return new ItemResponse("SUCCESS", message, path, requestId, Instant.now());
	}

	public static ItemResponse failure(String message, String path, String requestId) {
		return new ItemResponse("FAILURE", message, path, requestId, Instant.now());
	}
}