package com.jecrc;


import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public class Main {
    static void main() {
//        ApplicationContext context=new AnnotationConfigApplicationContext(AppConfig.class);
       ClassPathXmlApplicationContext context=new ClassPathXmlApplicationContext("AppConfig.xml");
//        OrderService order2=context.getBean("orderService",OrderService.class);
//        order2.PlaceOrder();
//
//        PaymentService payment=context.getBean("paymentService",PaymentService.class);
//        payment.pay();
//
//        OrderService order=context.getBean("orderServiceBean1",OrderService.class);
        //Dependency Injection by XML

//        OrderService order=context.getBean("orderService",OrderService.class);
//        order.placeOrder();

        UserService service=context.getBean(UserService.class);
//        System.out.println(service.getUsernames());

        context.close();
    }
}
