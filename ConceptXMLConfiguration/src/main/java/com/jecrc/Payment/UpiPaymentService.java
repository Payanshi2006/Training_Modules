package com.jecrc.Payment;

public class UpiPaymentService implements PaymentService{
    @Override
    public void pay() {
        System.out.println("Paying via UPI");
    }
}
