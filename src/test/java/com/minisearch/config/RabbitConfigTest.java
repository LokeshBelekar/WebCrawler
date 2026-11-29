package com.minisearch.config;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;

import static org.junit.jupiter.api.Assertions.*;

// Unit tests verifying RabbitMQ queue declarations, dead-letter exchanges, and routing keys.
class RabbitConfigTest {

    private final RabbitConfig rabbitConfig = new RabbitConfig();

    @Test
    void queuesAndDeadLetterExchanges_ShouldBeCorrectlyConfigured() {
        DirectExchange dlx = rabbitConfig.deadLetterExchange();
        assertEquals(RabbitConfig.DLX_EXCHANGE, dlx.getName());

        Queue urlDlq = rabbitConfig.urlDeadLetterQueue();
        assertEquals(RabbitConfig.URL_DLQ, urlDlq.getName());

        Queue pageDlq = rabbitConfig.pageDeadLetterQueue();
        assertEquals(RabbitConfig.PAGE_DLQ, pageDlq.getName());

        Queue urlQueue = rabbitConfig.urlQueue();
        assertEquals(RabbitConfig.URL_QUEUE, urlQueue.getName());
        assertEquals(RabbitConfig.DLX_EXCHANGE, urlQueue.getArguments().get("x-dead-letter-exchange"));
        assertEquals(RabbitConfig.URL_DLQ, urlQueue.getArguments().get("x-dead-letter-routing-key"));

        Queue pageQueue = rabbitConfig.pageQueue();
        assertEquals(RabbitConfig.PAGE_QUEUE, pageQueue.getName());
        assertEquals(RabbitConfig.DLX_EXCHANGE, pageQueue.getArguments().get("x-dead-letter-exchange"));
        assertEquals(RabbitConfig.PAGE_DLQ, pageQueue.getArguments().get("x-dead-letter-routing-key"));

        Binding urlBinding = rabbitConfig.urlDlqBinding(urlDlq, dlx);
        assertNotNull(urlBinding);
        assertEquals(RabbitConfig.URL_DLQ, urlBinding.getRoutingKey());

        Binding pageBinding = rabbitConfig.pageDlqBinding(pageDlq, dlx);
        assertNotNull(pageBinding);
        assertEquals(RabbitConfig.PAGE_DLQ, pageBinding.getRoutingKey());
    }

    @Test
    void messageRecoverer_ShouldBeRejectAndDontRequeue() {
        org.springframework.amqp.rabbit.retry.MessageRecoverer recoverer = rabbitConfig.messageRecoverer();
        assertNotNull(recoverer);
        assertTrue(recoverer instanceof org.springframework.amqp.rabbit.retry.RejectAndDontRequeueRecoverer);
    }
}

