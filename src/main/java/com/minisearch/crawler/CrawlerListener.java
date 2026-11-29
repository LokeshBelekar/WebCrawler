package com.minisearch.crawler;

import com.minisearch.common.UrlMessage;
import com.minisearch.config.RabbitConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

// RabbitMQ message listener that consumes URLs from url.queue when the crawler profile is active.
@Component
@Profile("crawler")
public class CrawlerListener {

    private final CrawlerService crawlerService;

    public CrawlerListener(CrawlerService crawlerService) {
        this.crawlerService = crawlerService;
    }

    @RabbitListener(queues = RabbitConfig.URL_QUEUE)
    public void onUrlMessage(UrlMessage message) {
        crawlerService.processUrl(message);
    }
}

