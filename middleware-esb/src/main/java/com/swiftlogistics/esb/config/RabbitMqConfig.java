package com.swiftlogistics.esb.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    @Value("${swiftlogistics.rabbitmq.exchange}")
    private String exchange;

    @Value("${swiftlogistics.rabbitmq.queue}")
    private String queue;

    @Value("${swiftlogistics.rabbitmq.dlq}")
    private String dlq;

    @Value("${swiftlogistics.rabbitmq.routing-key}")
    private String routingKey;

    @Bean
    public TopicExchange trackingExchange() {
        return new TopicExchange(exchange);
    }

    @Bean
    public Queue trackingQueue() {
        return QueueBuilder.durable(queue)
                .withArgument("x-dead-letter-exchange", "")
                .withArgument("x-dead-letter-routing-key", dlq)
                .build();
    }

    @Bean
    public Queue deadLetterQueue() {
        return QueueBuilder.durable(dlq).build();
    }

    @Bean
    public Binding binding(Queue trackingQueue, TopicExchange trackingExchange) {
        return BindingBuilder.bind(trackingQueue).to(trackingExchange).with(routingKey);
    }

    @Bean
    public Binding dlqBinding(Queue deadLetterQueue, TopicExchange trackingExchange) {
        return BindingBuilder.bind(deadLetterQueue).to(trackingExchange).with(dlq);
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
