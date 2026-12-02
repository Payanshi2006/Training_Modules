package com.jecrc;


import org.springframework.stereotype.Component;

@Component
public class PaymentService {
    public void pay(){
        System.out.println("Payment created");
    }

//    public PaymentService(){
//        System.out.println("Payment");
//    }

}
