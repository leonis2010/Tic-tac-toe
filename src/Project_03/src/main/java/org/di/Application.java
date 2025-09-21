package org.di;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"org.di", "org.web", "org.domain", "org.datasource"})
public class Application {
    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}