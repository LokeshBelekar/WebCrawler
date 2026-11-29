package com.minisearch.admin;

import com.minisearch.config.RabbitConfig;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitAdmin;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

// Unit tests validating retrieval of dead-letter queue metrics from RabbitMQ.
@ExtendWith(MockitoExtension.class)
class AdminDlqServiceTest {

    @Mock
    private RabbitAdmin rabbitAdmin;

    private AdminDlqService adminDlqService;

    @BeforeEach
    void setUp() {
        adminDlqService = new AdminDlqService(rabbitAdmin);
    }

    @Test
    void getDlqStatus_ShouldReturnCorrectQueueCounts() {
        Properties urlDlqProps = new Properties();
        urlDlqProps.put(RabbitAdmin.QUEUE_MESSAGE_COUNT, 3);
        when(rabbitAdmin.getQueueProperties(RabbitConfig.URL_DLQ)).thenReturn(urlDlqProps);

        Properties pageDlqProps = new Properties();
        pageDlqProps.put(RabbitAdmin.QUEUE_MESSAGE_COUNT, 7);
        when(rabbitAdmin.getQueueProperties(RabbitConfig.PAGE_DLQ)).thenReturn(pageDlqProps);

        DlqResponse response = adminDlqService.getDlqStatus();

        assertEquals(3L, response.getUrlDlqCount());
        assertEquals(7L, response.getPageDlqCount());
    }

    @Test
    void getDlqStatus_WhenPropertiesNull_ShouldReturnZeroes() {
        when(rabbitAdmin.getQueueProperties(RabbitConfig.URL_DLQ)).thenReturn(null);
        when(rabbitAdmin.getQueueProperties(RabbitConfig.PAGE_DLQ)).thenReturn(null);

        DlqResponse response = adminDlqService.getDlqStatus();

        assertEquals(0L, response.getUrlDlqCount());
        assertEquals(0L, response.getPageDlqCount());
    }
}
