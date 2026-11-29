package com.minisearch.admin;

import com.minisearch.config.RabbitConfig;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.stereotype.Service;

import java.util.Properties;

// Service retrieving dead-letter queue metrics from RabbitMQ.
@Service
public class AdminDlqService {

    private final RabbitAdmin rabbitAdmin;

    public AdminDlqService(RabbitAdmin rabbitAdmin) {
        this.rabbitAdmin = rabbitAdmin;
    }

    public DlqResponse getDlqStatus() {
        long urlDlqCount = getQueueSize(RabbitConfig.URL_DLQ);
        long pageDlqCount = getQueueSize(RabbitConfig.PAGE_DLQ);
        return new DlqResponse(urlDlqCount, pageDlqCount);
    }

    private long getQueueSize(String queueName) {
        try {
            Properties properties = rabbitAdmin.getQueueProperties(queueName);
            if (properties != null) {
                Object count = properties.get(RabbitAdmin.QUEUE_MESSAGE_COUNT);
                if (count instanceof Number) {
                    return ((Number) count).longValue();
                }
            }
        } catch (Exception ignored) {
            // Broker may be unavailable or queue empty
        }
        return 0L;
    }
}
