package com.example.medicinedemo.controller;

import com.example.medicinedemo.entity.Medicine;
import com.example.medicinedemo.service.MedicineService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/medicines")
@RequiredArgsConstructor
@Slf4j
public class MedicineController {

    private final MedicineService medicineService;

    @GetMapping("/{id}")
    public ResponseEntity<Medicine> getMedicine(@PathVariable Long id) {
        long startTime = System.currentTimeMillis();
        Optional<Medicine> medicine = medicineService.getMedicineById(id);
        long endTime = System.currentTimeMillis();

        log.info("⏱️ Response time: {} ms", (endTime - startTime));

        return medicine.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/sell/{id}")
    public ResponseEntity<Map<String, String>> sellMedicine(@PathVariable Long id) {
        log.info("🛒 SELL REQUEST - Medicine ID: {}", id);

        String result = medicineService.sellMedicine(id);

        Map<String, String> response = new HashMap<>();
        response.put("status", result.contains("thành công") ? "success" : "error");
        response.put("message", result);

        if (result.contains("thành công")) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.badRequest().body(response);
        }
    }

    /**
     * API mô phỏng 2 người dùng cùng mua hàng
     * Để test race condition và distributed lock
     */
    @PutMapping("/sell/{id}/concurrent")
    public ResponseEntity<Map<String, String>> sellMedicineConcurrent(@PathVariable Long id) {
        log.info("🔄 === CONCURRENT SELL TEST - Medicine ID: {} ===", id);

        // Tạo 2 thread mô phỏng 2 người dùng cùng mua
        Thread thread1 = new Thread(() -> {
            String result = medicineService.sellMedicine(id);
            System.out.println("👤 Người dùng 1 : " + result);
        }, "Thread-User-1");

        Thread thread2 = new Thread(() -> {
            String result = medicineService.sellMedicine(id);
            System.out.println("👤 Người dùng 2 : " + result);
        }, "Thread-User-2");

        // Start cả 2 thread cùng lúc
        thread1.start();
        thread2.start();

        // Đợi cả 2 thread hoàn thành
        try {
            thread1.join();
            thread2.join();
        } catch (InterruptedException e) {
            log.error("Thread interrupted", e);
            Thread.currentThread().interrupt();
        }

        Map<String, String> response = new HashMap<>();
        response.put("status", "success");
        response.put("message", "Đã chạy test concurrent cho medicine ID: " + id);
        response.put("detail", "Kiểm tra console log để xem kết quả");

        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/import")
    public ResponseEntity<Medicine> importMedicine(
            @PathVariable Long id,
            @RequestParam int quantity) {

        log.info("📦 IMPORT REQUEST - ID: {}, Quantity: {}", id, quantity);

        try {
            Medicine updated = medicineService.importMedicine(id, quantity);
            log.info("✅ Import successful! New stock: {}", updated.getQuantityInStock());
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            log.error("❌ Import failed: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/{id}/export")
    public ResponseEntity<Medicine> exportMedicine(
            @PathVariable Long id,
            @RequestParam int quantity) {

        log.info("📤 EXPORT REQUEST - ID: {}, Quantity: {}", id, quantity);

        try {
            Medicine updated = medicineService.exportMedicine(id, quantity);
            log.info("✅ Export successful! New stock: {}", updated.getQuantityInStock());
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            log.error("❌ Export failed: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping
    public ResponseEntity<Medicine> createMedicine(@RequestBody Medicine medicine) {
        log.info("➕ CREATE NEW MEDICINE: {}", medicine.getName());
        Medicine created = medicineService.createMedicine(medicine);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Medicine> updateMedicine(
            @PathVariable Long id,
            @RequestBody Medicine medicineRequest) {

        medicineRequest.setId(id);
        try {
            Medicine updated = medicineService.updateMedicine(medicineRequest);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteMedicine(@PathVariable Long id) {
        medicineService.deleteMedicine(id);
        return ResponseEntity.noContent().build();
    }
}