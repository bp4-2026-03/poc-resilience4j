package com.github.sanchezih.ratelimiter.dto.response;

import java.time.Instant;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ItemResponse {
	private String status;
	private String message;
	private String path;
	private String requestId;
	private Instant timestamp;
}