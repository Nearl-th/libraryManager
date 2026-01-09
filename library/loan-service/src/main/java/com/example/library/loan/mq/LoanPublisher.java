package com.example.library.loan.mq;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class LoanPublisher {
    private final RabbitTemplate rabbitTemplate;

    public LoanPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishCreated(LoanEvents.LoanCreatedEvent event) {
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, "loan.created", event);
    }

    public void publishReturned(LoanEvents.LoanReturnedEvent event) {
        rabbitTemplate.convertAndSend(RabbitConfig.EXCHANGE, "loan.returned", event);
    }
}
