package com.example.medicinedemo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AlertMessage {
    private String topicListen;
    private String type;
    private String message;

    public AlertMessage(String type, String message) {
        this.type = type;
        this.message = message;
    }
}