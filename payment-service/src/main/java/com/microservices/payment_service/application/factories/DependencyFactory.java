package com.microservices.payment_service.application.factories;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.microservices.payment_service.application.useCases.PayUseCase;
import com.microservices.payment_service.infrastructure.message.impl.MessageConsumerRabbitMQ;
import com.microservices.payment_service.infrastructure.message.interfaces.IMessageConsumer;

@Configuration
public class DependencyFactory {

    @Bean
    public PayUseCase payUseCase() {
        return new PayUseCase();
    }

    @Bean
    public IMessageConsumer messageConsumer(PayUseCase payUseCase) {
        return new MessageConsumerRabbitMQ(List.of(payUseCase));
    }

}
