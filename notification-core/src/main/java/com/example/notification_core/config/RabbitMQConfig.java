package com.example.notification_core.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import jakarta.annotation.PostConstruct;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "notification.exchange";
    public static final String EMAIL_QUEUE = "notification.email.queue";
    public static final String PUSH_QUEUE = "notification.push.queue";
    public static final String STATUS_QUEUE = "notification.status.queue";
    public static final String EMAIL_ROUTING_KEY = "notification.email";
    public static final String PUSH_ROUTING_KEY = "notification.push";
    public static final String STATUS_ROUTING_KEY = "notification.status";


    @Bean
    public RabbitAdmin rabbitAdmin(ConnectionFactory connectionFactory) {
        return new RabbitAdmin(connectionFactory);
    }

    @Bean
    public CommandLineRunner initRabbit(RabbitAdmin rabbitAdmin) {
        return args -> {
            rabbitAdmin.declareExchange(exchange());
            rabbitAdmin.declareQueue(emailQueue());
            rabbitAdmin.declareQueue(pushQueue());
            rabbitAdmin.declareQueue(statusQueue());
            rabbitAdmin.declareBinding(emailBinding());
            rabbitAdmin.declareBinding(pushBinding());
            rabbitAdmin.declareBinding(statusBinding());
        };
    }

    @Bean
    public DirectExchange exchange() {
        return new DirectExchange(EXCHANGE);
    }

    @Bean
    public Queue emailQueue() {
        return new Queue(EMAIL_QUEUE);
    }

    @Bean
    public Queue pushQueue() {
        return new Queue(PUSH_QUEUE);
    }

    @Bean
    public Queue statusQueue() { return new Queue(STATUS_QUEUE); }

    @Bean
    public Binding emailBinding() {
        return BindingBuilder.bind(emailQueue()).to(exchange()).with(EMAIL_ROUTING_KEY);
    }

    @Bean
    public Binding pushBinding() {
        return BindingBuilder.bind(pushQueue()).to(exchange()).with(PUSH_ROUTING_KEY);
    }

    @Bean
    public Binding statusBinding() { return BindingBuilder.bind(statusQueue()).to(exchange()).with(STATUS_ROUTING_KEY); }
    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        return new Jackson2JsonMessageConverter(mapper);
    }
}