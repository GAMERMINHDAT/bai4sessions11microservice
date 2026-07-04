package com.example.medicinedemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class MedicinedemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(MedicinedemoApplication.class, args);
        System.out.println("\n========================================");
        System.out.println("🚀 Medicine Demo Application Started!");
        System.out.println("📦 Redis Cache with TTL");
        System.out.println("📡 Redis Pub/Sub is ready!");
        System.out.println("🔒 Distributed Lock with Redisson!");
        System.out.println("========================================\n");
    }
}