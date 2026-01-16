package com.example.companyms.company.messaging;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfiguration {

    @Bean
    public Queue companyRatingQueue() {
        return new Queue("companyRatingQueue", true); // durable queue
    }

    @Bean
    public MessageConverter jsonMessageConverter() {
        // For Spring AMQP 4.0+, use JacksonJsonMessageConverter (replacement for deprecated Jackson2JsonMessageConverter)
        // JacksonJsonMessageConverter is the recommended replacement for Jackson2JsonMessageConverter
        // It works with Jackson 3 and is not deprecated
        // It uses Spring's auto-configured ObjectMapper automatically
        return new JacksonJsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(final ConnectionFactory connectionFactory, 
                                         final MessageConverter messageConverter) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter);
        return rabbitTemplate;
    }
}