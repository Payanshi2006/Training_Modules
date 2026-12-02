package org.jecrc;

import org.jecrcuniversity.cartService;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

public class Main {
    public static void main(String[] args) {
        System.out.println("Hello");
//        org.jecrcf.OrderService obj = new org.jecrcf.OrderService();
//        obj.placeOrder();
//      org.jecrcf.payment.paymentService service = new org.jecrcf.payment.paymentService();
//      org.jecrcf.OrderService order = new org.jecrcf.OrderService(service);
//      order.placeOrder();
        ApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class);
        OrderService order =context.getBean(OrderService.class);
        order.placeOrder();
//      System.out.println("--------Added from External JAR-------");002
      cartService cart = new cartService();
      cart.addToCart();
//      paymentService payment = context.getBean(paymentService.class);
//      payment.pay();
        //UseCase 1
      User user = context.getBean(User.class);
//      System.out.println("User Name: " +user.getName());
//      System.out.println("User Age: " +user.getAge());
//      //UseCase 2
      cartService cart1 = context.getBean(cartService.class);
      cart1.addToCart();

    }
}