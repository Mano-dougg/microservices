package com.microservices.payment_service.infrastructure.message.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.microservices.payment_service.application.config.rabbitmq.RabbitMQConfig;
import com.microservices.payment_service.domain.model.Observer;
import com.microservices.payment_service.domain.model.Order;
import com.microservices.payment_service.infrastructure.message.interfaces.IMessageConsumer;

@Component
public class MessageConsumerRabbitMQ implements IMessageConsumer {
    List<Observer> observers = new ArrayList<Observer>();

    public MessageConsumerRabbitMQ(List<Observer> observers) {
        this.observers = observers;
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_NAME)
    @Override
    public void receive(Order order) {
        System.out.println("📩 Mensagem recebida: " + order);
        notifyObservers();
    }

    public void addObserver(Observer observer) {
        observers.add(observer);
    }

    public void removeObserver(Observer observer) {
        observers.remove(observer);
    }

    private void notifyObservers() {
        for (Observer observer : observers) {
            observer.execute();
        }
    }
}
