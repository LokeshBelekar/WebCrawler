package com.minisearch.indexer;

import com.minisearch.common.PageMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

// Unit tests validating that IndexListener delegates incoming page messages to IndexService.
@ExtendWith(MockitoExtension.class)
class IndexListenerTest {

    @Mock
    private IndexService indexService;

    private IndexListener indexListener;

    @BeforeEach
    void setUp() {
        indexListener = new IndexListener(indexService);
    }

    @Test
    void onPageMessage_ShouldDelegateToIndexService() {
        PageMessage message = new PageMessage(100L, "Sample web page content for indexing");
        indexListener.onPageMessage(message);

        verify(indexService).indexPage(100L, "Sample web page content for indexing");
    }
}

