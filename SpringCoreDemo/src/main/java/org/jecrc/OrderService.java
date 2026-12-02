package org.jecrc;

import org.jecrc.payment.paymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

//@Component
public class OrderService {
    //Field Injection Method
    //   @Autowired
    private paymentService service;
//    public OrderService(@Qualifier("cp") paymentService service)
//    {
//        this.service=service;
//    }
    //Constructor Injection
//    @Autowired
//    public OrderService(paymentService service)
//    {
//        this.service=service;
//    }
    //   Setter Injection Method
    @Autowired
    public void setService(paymentService service) {
        this.service = service;
    }

    public void placeOrder(){
        service.pay();
        System.out.println("Order Placed...");
    }

}