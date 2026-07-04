package com.example.medicinedemo.controller;

import com.example.medicinedemo.dto.AlertMessage;
import com.example.medicinedemo.service.AlertPublisherService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/alerts")
@RequiredArgsConstructor
@Slf4j
public class AlertController {

    private final AlertPublisherService alertPublisherService;

    @PostMapping
    public ResponseEntity<Map<String, String>> sendAlert(@RequestBody AlertMessage alertMessage) {
        log.info("📨 Nhận request gửi alert: type={}, message={}",
                alertMessage.getType(), alertMessage.getMessage());

        if (alertMessage.getTopicListen() != null) {
            alertPublisherService.sendAlertWithTopic(
                    alertMessage.getTopicListen(),
                    alertMessage.getType(),
                    alertMessage.getMessage()
            );
        } else {
            alertPublisherService.sendAlert(alertMessage.getType(), alertMessage.getMessage());
        }

        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Đã gửi thông báo đến kênh: pharmacy-alerts");

        return ResponseEntity.ok(response);
    }

    @GetMapping("/send")
    public ResponseEntity<Map<String, String>> sendAlertSimple(
            @RequestParam String type,
            @RequestParam String message) {

        log.info("📨 Gửi alert đơn giản: type={}, message={}", type, message);
        alertPublisherService.sendAlert(type, message);

        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Đã gửi thông báo thành công!");

        return ResponseEntity.ok(response);
    }
}