package com.queuefree;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class QueueFreeApplication {
    public static void main(String[] args) {
        SpringApplication.run(QueueFreeApplication.class, args);
    }
}
