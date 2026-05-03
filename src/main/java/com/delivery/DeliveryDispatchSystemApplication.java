package com.delivery;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DeliveryDispatchSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(DeliveryDispatchSystemApplication.class, args);
    }

}