package com.minisearch.crawler;

import com.minisearch.common.PageMessage;
import com.minisearch.common.UrlMessage;
import com.minisearch.config.RabbitConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

// Component responsible for publishing URL and page messages to RabbitMQ queues.
@Component
public class CrawlerProducer {

    private final RabbitTemplate rabbitTemplate;

    public CrawlerProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendUrl(UrlMessage message) {
        rabbitTemplate.convertAndSend(RabbitConfig.URL_QUEUE, message);
    }

    public void sendPage(PageMessage message) {
        rabbitTemplate.convertAndSend(RabbitConfig.PAGE_QUEUE, message);
    }
}

