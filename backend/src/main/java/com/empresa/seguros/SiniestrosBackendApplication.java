package com.empresa.seguros;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SiniestrosBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(SiniestrosBackendApplication.class, args);
    }
}
