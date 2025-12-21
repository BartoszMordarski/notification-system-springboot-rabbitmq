package com.example.notification_core.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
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

    public static final String EMAIL_QUEUE_HIGH = "notification.email.queue.high";
    public static final String EMAIL_QUEUE_LOW = "notification.email.queue.low";

    public static final String PUSH_QUEUE_HIGH = "notification.push.queue.high";
    public static final String PUSH_QUEUE_LOW = "notification.push.queue.low";

    public static final String STATUS_QUEUE = "notification.status.queue";

    public static final String EMAIL_HIGH_ROUTING_KEY = "notification.email.high";
    public static final String EMAIL_LOW_ROUTING_KEY = "notification.email.low";

    public static final String PUSH_HIGH_ROUTING_KEY = "notification.push.high";
    public static final String PUSH_LOW_ROUTING_KEY = "notification.push.low";

    public static final String STATUS_ROUTING_KEY = "notification.status";

    @Bean
    public RabbitAdmin rabbitAdmin(ConnectionFactory connectionFactory) {
        return new RabbitAdmin(connectionFactory);
    }

    @Bean
    public CommandLineRunner initRabbit(RabbitAdmin rabbitAdmin) {
        return args -> {
            rabbitAdmin.declareExchange(exchange());

            rabbitAdmin.declareQueue(emailQueueHigh());
            rabbitAdmin.declareQueue(emailQueueLow());
            rabbitAdmin.declareQueue(pushQueueHigh());
            rabbitAdmin.declareQueue(pushQueueLow());
            rabbitAdmin.declareQueue(statusQueue());

            rabbitAdmin.declareBinding(emailHighBinding());
            rabbitAdmin.declareBinding(emailLowBinding());
            rabbitAdmin.declareBinding(pushHighBinding());
            rabbitAdmin.declareBinding(pushLowBinding());
            rabbitAdmin.declareBinding(statusBinding());
        };
    }

    @Bean
    public DirectExchange exchange() {
        return new DirectExchange(EXCHANGE);
    }


    @Bean
    public Queue emailQueueHigh() {
        return QueueBuilder.durable(EMAIL_QUEUE_HIGH).build();
    }

    @Bean
    public Queue emailQueueLow() {
        return QueueBuilder.durable(EMAIL_QUEUE_LOW).build();
    }


    @Bean
    public Queue pushQueueHigh() {
        return QueueBuilder.durable(PUSH_QUEUE_HIGH).build();
    }

    @Bean
    public Queue pushQueueLow() {
        return QueueBuilder.durable(PUSH_QUEUE_LOW).build();
    }


    @Bean
    public Queue statusQueue() {
        return QueueBuilder.durable(STATUS_QUEUE).build();
    }


    @Bean
    public Binding emailHighBinding() {
        return BindingBuilder
                .bind(emailQueueHigh())
                .to(exchange())
                .with(EMAIL_HIGH_ROUTING_KEY);
    }

    @Bean
    public Binding emailLowBinding() {
        return BindingBuilder
                .bind(emailQueueLow())
                .to(exchange())
                .with(EMAIL_LOW_ROUTING_KEY);
    }

    @Bean
    public Binding pushHighBinding() {
        return BindingBuilder
                .bind(pushQueueHigh())
                .to(exchange())
                .with(PUSH_HIGH_ROUTING_KEY);
    }

    @Bean
    public Binding pushLowBinding() {
        return BindingBuilder
                .bind(pushQueueLow())
                .to(exchange())
                .with(PUSH_LOW_ROUTING_KEY);
    }

    @Bean
    public Binding statusBinding() {
        return BindingBuilder
                .bind(statusQueue())
                .to(exchange())
                .with(STATUS_ROUTING_KEY);
    }


    @Bean
    public Jackson2JsonMessageConverter messageConverter() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        return new Jackson2JsonMessageConverter(mapper);
    }
}
