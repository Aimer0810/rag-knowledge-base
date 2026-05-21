package com.rag.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {"com.rag"})
public class RagServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(RagServerApplication.class, args);
    }
}
