package com.ims;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the Inventory Management System (IMS) application.
 * This Spring Boot application provides a web-based interface for managing
 * product inventory, suppliers, stock levels, and sales/purchase transactions.
 */
@SpringBootApplication
public class ImsApplication {

    public static void main(String[] args) {
        SpringApplication.run(ImsApplication.class, args);
    }
}
