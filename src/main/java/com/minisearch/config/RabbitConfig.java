package com.minisearch.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.rabbit.retry.MessageRecoverer;
import org.springframework.amqp.rabbit.retry.RejectAndDontRequeueRecoverer;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.autoconfigure.amqp.SimpleRabbitListenerContainerFactoryConfigurer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Spring AMQP configuration defining message queues, dead-letter exchanges, and JSON converters.
@Configuration
public class RabbitConfig {

    public static final String URL_QUEUE = "url.queue";
    public static final String URL_DLQ = "url.dlq";
    public static final String PAGE_QUEUE = "page.queue";
    public static final String PAGE_DLQ = "page.dlq";
    public static final String DLX_EXCHANGE = "minisearch.dlx";

    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(DLX_EXCHANGE);
    }

    @Bean
    public Queue urlDeadLetterQueue() {
        return QueueBuilder.durable(URL_DLQ).build();
    }

    @Bean
    public Binding urlDlqBinding(Queue urlDeadLetterQueue, DirectExchange deadLetterExchange) {
        return BindingBuilder.bind(urlDeadLetterQueue).to(deadLetterExchange).with(URL_DLQ);
    }

    @Bean
    public Queue urlQueue() {
        return QueueBuilder.durable(URL_QUEUE)
                .deadLetterExchange(DLX_EXCHANGE)
                .deadLetterRoutingKey(URL_DLQ)
                .build();
    }

    @Bean
    public Queue pageDeadLetterQueue() {
        return QueueBuilder.durable(PAGE_DLQ).build();
    }

    @Bean
    public Binding pageDlqBinding(Queue pageDeadLetterQueue, DirectExchange deadLetterExchange) {
        return BindingBuilder.bind(pageDeadLetterQueue).to(deadLetterExchange).with(PAGE_DLQ);
    }

    @Bean
    public Queue pageQueue() {
        return QueueBuilder.durable(PAGE_QUEUE)
                .deadLetterExchange(DLX_EXCHANGE)
                .deadLetterRoutingKey(PAGE_DLQ)
                .build();
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, MessageConverter jsonMessageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(jsonMessageConverter);
        return template;
    }

    @Bean
    public RabbitAdmin rabbitAdmin(ConnectionFactory connectionFactory) {
        return new RabbitAdmin(connectionFactory);
    }

    @Bean
    public MessageRecoverer messageRecoverer() {
        return new RejectAndDontRequeueRecoverer();
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            SimpleRabbitListenerContainerFactoryConfigurer configurer,
            MessageConverter jsonMessageConverter) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        configurer.configure(factory, connectionFactory);
        factory.setMessageConverter(jsonMessageConverter);
        return factory;
    }
}

