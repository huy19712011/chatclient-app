package com.example.chatclient;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point. Activate exactly one variant with a Spring profile (v1..v6), e.g.:
 *
 *   mvn spring-boot:run -Dspring-boot.run.profiles=v1
 */
@SpringBootApplication
public class ChatClientApplication {

    public static void main(String[] args) {
        SpringApplication.run(ChatClientApplication.class, args);
    }
}
