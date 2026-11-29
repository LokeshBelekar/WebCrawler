package com.minisearch.crawler;

import com.minisearch.common.UrlMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

// Unit tests verifying that CrawlerListener properly delegates received messages to CrawlerService.
@ExtendWith(MockitoExtension.class)
class CrawlerListenerTest {

    @Mock
    private CrawlerService crawlerService;

    private CrawlerListener crawlerListener;

    @BeforeEach
    void setUp() {
        crawlerListener = new CrawlerListener(crawlerService);
    }

    @Test
    void onUrlMessage_ShouldDelegateToCrawlerService() {
        UrlMessage message = new UrlMessage(1L, "https://example.com", 0);
        crawlerListener.onUrlMessage(message);

        verify(crawlerService).processUrl(message);
    }
}

