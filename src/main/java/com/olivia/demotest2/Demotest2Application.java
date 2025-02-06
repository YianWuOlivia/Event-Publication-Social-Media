package com.olivia.demotest2;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;

@ServletComponentScan
@SpringBootApplication
@OpenAPIDefinition
//@OpenAPIDefinition
public class Demotest2Application {

    public static void main(String[] args) {
        SpringApplication.run(Demotest2Application.class, args);
    }

}
