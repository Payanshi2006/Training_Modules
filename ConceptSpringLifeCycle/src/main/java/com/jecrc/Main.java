package com.jecrc;

import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Configuration;

public class Main {
    static void main() {
//        System.out.println("Hello");
//        ApplicationContext context=new AnnotationConfigApplicationContext(AppConfig.class);
        ConfigurableApplicationContext context=new AnnotationConfigApplicationContext(AppConfig.class);
//        OrderService order=context.getBean(OrderService.class);
//        order.placeOrder();

//        String beanValue=context.getBean(String.class);
//        System.out.println(beanValue);
//
//        int num=context.getBean(int.class);
//        System.out.println(num);
//
//        AppConfig obj=context.getBean(AppConfig.class);
//        obj.demo();


        CartService cart=context.getBean(CartService.class);
        System.out.println(cart.getValue(1));
        context.close();

    }
}
