package org.example.antiplagiarism.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE_NAME = "antiplagiarism-exchange";
    public static final String ROUTING_KEY_WORK_SUBMITTED = "work.submitted";
    public static final String ROUTING_KEY_GRADE_ASSIGNED = "grade.assigned";

    @Bean
    public TopicExchange antiplagiarismExchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }
}
