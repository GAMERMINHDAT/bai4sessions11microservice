package com.example.medicinedemo.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class AlertSubscriberService {

    public void handleAlert(String message) {
        try {
            log.info("📥 Nhận được message từ Redis Pub/Sub");
            log.info("📝 Raw message: {}", message);

            String type = extractValue(message, "type");
            String msg = extractValue(message, "message");
            String topic = extractValue(message, "topicListen");

            displayAlert(type, msg, topic);

        } catch (Exception e) {
            log.error("❌ Lỗi xử lý message: {}", e.getMessage());
            displayRawAlert(message);
        }
    }

    private String extractValue(String json, String key) {
        String searchKey = "\"" + key + "\"";
        int keyIndex = json.indexOf(searchKey);
        if (keyIndex == -1) return null;

        int colonIndex = json.indexOf(":", keyIndex);
        if (colonIndex == -1) return null;

        int startQuote = json.indexOf("\"", colonIndex + 1);
        if (startQuote == -1) return null;

        int endQuote = json.indexOf("\"", startQuote + 1);
        if (endQuote == -1) return null;

        return json.substring(startQuote + 1, endQuote);
    }

    private void displayAlert(String type, String message, String topic) {
        System.out.println("\n========================================");
        System.out.println("📢 === THÔNG BÁO DASHBOARD QUẢN LÝ ===");
        System.out.println("========================================");
        if (topic != null) System.out.println("📌 Topic: " + topic);
        System.out.println("🏷️  Type : " + (type != null ? type : "UNKNOWN"));
        System.out.println("📝 Nội dung: " + (message != null ? message : "Không có nội dung"));
        System.out.println("========================================\n");
    }

    private void displayRawAlert(String message) {
        System.out.println("\n========================================");
        System.out.println("📢 === THÔNG BÁO DASHBOARD QUẢN LÝ ===");
        System.out.println("========================================");
        System.out.println("📝 Raw Message: " + message);
        System.out.println("========================================\n");
    }
}