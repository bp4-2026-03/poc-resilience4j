package com.github.sanchezih.retry.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Configuration;

import io.github.resilience4j.retry.RetryRegistry;

@Configuration
public class RetryEventConfig {

	private static final Logger logger = LoggerFactory.getLogger(RetryEventConfig.class);

	/*----------------------------------------------------------------------------*/

	public RetryEventConfig(RetryRegistry retryRegistry) {

		retryRegistry.retry("itemServiceRetry").getEventPublisher()

				.onRetry(event -> logger.warn("EXECUTING RETRY #{} - REASON: {}", event.getNumberOfRetryAttempts(),
						event.getLastThrowable().getMessage()))

				.onSuccess(event -> logger.info("CALL SUCCEEDED ON ATTEMPT #{}", event.getNumberOfRetryAttempts() + 1))

				.onError(event -> logger.error("CALL FAILED AFTER {} RETRIES", event.getNumberOfRetryAttempts()));
	}
}
