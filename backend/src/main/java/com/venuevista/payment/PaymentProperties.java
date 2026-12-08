package com.venuevista.payment;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * @param webhookSecret shared with the payment provider, used to sign callbacks
 */
@ConfigurationProperties(prefix = "venue-vista.payments")
public record PaymentProperties(String webhookSecret) {

	public PaymentProperties {
		if (webhookSecret == null || webhookSecret.isBlank()) {
			throw new IllegalArgumentException("venue-vista.payments.webhook-secret must be set");
		}
	}

}
