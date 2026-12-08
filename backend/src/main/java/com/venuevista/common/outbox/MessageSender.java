package com.venuevista.common.outbox;

/**
 * Whatever actually delivers an outbox message.
 */
public interface MessageSender {

	void send(OutboxMessage message);

}
