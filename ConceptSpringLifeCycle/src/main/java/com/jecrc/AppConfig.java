package com.jecrc;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@ComponentScan("com.jecrc")
public class AppConfig {
//    @Bean
//    public String createBean(){
//        return "hello from Bean";
//    }
//
//    @Bean
//    public int name(){
//        return 54;
//    }
//
//    //Method Declaration without Bean
    public void demo(){
        System.out.println("Demo.....");
    }
//    @Bean(initMethod = "start",destroyMethod = "stop")
//    public CartService getCartBean(){
//        return new CartService();
//    }
}
