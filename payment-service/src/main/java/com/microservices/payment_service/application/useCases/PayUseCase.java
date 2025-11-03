package com.microservices.payment_service.application.useCases;

import com.microservices.payment_service.domain.model.Observer;

public class PayUseCase implements Observer {
   @Override
   public void execute() {
       System.out.println("Executing Pay Use Case");
       System.out.println("Payment processed successfully.");
   } 
}
