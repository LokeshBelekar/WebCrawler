package com.minisearch.indexer;

import com.minisearch.common.PageMessage;
import com.minisearch.config.RabbitConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

// RabbitMQ message listener that consumes crawled pages from page.queue when the indexer profile is active.
@Component
@Profile("indexer")
public class IndexListener {

    private final IndexService indexService;

    public IndexListener(IndexService indexService) {
        this.indexService = indexService;
    }

    @RabbitListener(queues = RabbitConfig.PAGE_QUEUE)
    public void onPageMessage(PageMessage message) {
        indexService.indexPage(message.getPageId(), message.getText());
    }
}

