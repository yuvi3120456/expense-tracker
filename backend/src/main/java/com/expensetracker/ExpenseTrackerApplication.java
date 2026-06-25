package com.expensetracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Application entry point.
 *
 * @SpringBootApplication is a convenience annotation that combines:
 *   - @Configuration      : marks this class as a source of bean definitions
 *   - @EnableAutoConfiguration : tells Spring Boot to auto-configure beans based on
 *                                the jars on the classpath (e.g. seeing spring-boot-starter-web
 *                                triggers auto-config of an embedded Tomcat + DispatcherServlet)
 *   - @ComponentScan      : scans this package and sub-packages for @Component,
 *                           @Service, @Repository, @Controller, @RestController beans
 */
@SpringBootApplication
public class ExpenseTrackerApplication {

    public static void main(String[] args) {
        SpringApplication.run(ExpenseTrackerApplication.class, args);
    }

}
