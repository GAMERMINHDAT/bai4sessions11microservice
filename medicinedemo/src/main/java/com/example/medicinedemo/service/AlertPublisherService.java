package com.example.medicinedemo.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertPublisherService {

    private final RedisTemplate<String, Object> redisTemplate;
    private static final String ALERT_CHANNEL = "pharmacy-alerts";

    public void sendAlert(String type, String message) {
        String jsonMessage = String.format(
                "{\"type\":\"%s\",\"message\":\"%s\"}",
                type, message
        );

        redisTemplate.convertAndSend(ALERT_CHANNEL, jsonMessage);
        log.info("📤 Đã gửi thông báo đến kênh: {}", ALERT_CHANNEL);
        log.info("📝 Nội dung: {}", jsonMessage);
    }

    public void sendAlertWithTopic(String topic, String type, String message) {
        String jsonMessage = String.format(
                "{\"topicListen\":\"%s\",\"type\":\"%s\",\"message\":\"%s\"}",
                topic, type, message
        );

        redisTemplate.convertAndSend(ALERT_CHANNEL, jsonMessage);
        log.info("📤 Đã gửi thông báo đến kênh: {}", ALERT_CHANNEL);
        log.info("📝 Nội dung: {}", jsonMessage);
    }
}