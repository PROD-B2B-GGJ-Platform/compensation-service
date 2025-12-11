package com.platform.operations.compensation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.kafka.annotation.EnableKafka;

@SpringBootApplication
@EnableKafka
public class CompensationServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(CompensationServiceApplication.java, args);
    }
}

