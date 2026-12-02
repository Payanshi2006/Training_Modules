package org.jecrc;

import org.jecrc.payment.upiPayment;
import org.jecrcuniversity.cartService;
import org.jecrc.payment.cardPayment;
import org.jecrc.payment.paymentService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
@ComponentScan("org.jecrc")
public class AppConfig {
    //Empty
    @Bean
    public User createUser()
    {

        return new User("Payanshi",20);
    }
    @Bean
    public cartService createCartService(){

        return new cartService();
    }
    @Primary
    @Bean
    public paymentService createPaymentService(){

        return new cardPayment();
    }
    //    @Bean
//    public OrderService createOrderService(paymentService service){
//        return new OrderService(service);
//    }
    @Bean
    public OrderService createOrderService(paymentService service) {
//        OrderService order = new OrderService();
        return new OrderService();
    }
    @Bean
    public paymentService createUPIPayment(){
        return new upiPayment();
    }

}