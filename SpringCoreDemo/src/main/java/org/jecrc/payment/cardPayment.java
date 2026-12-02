package org.jecrc.payment;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Qualifier("cp")
@Component
public class cardPayment implements paymentService {
    @Override
    public void pay(){

        System.out.println("Card Payment");
    }

}
