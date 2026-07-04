package com.example.medicinedemo.service;

import com.example.medicinedemo.entity.Medicine;
import com.example.medicinedemo.repository.MedicineRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class MedicineService {

    private final MedicineRepository medicineRepository;
    private final AlertPublisherService alertPublisherService;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String LOCK_KEY_PREFIX = "lock:medicine:";
    private static final long MAX_WAIT_TIME = 3000; // 3 giây
    private static final long RETRY_INTERVAL = 100; // 100ms

    @Cacheable(value = "medicines", key = "#id")
    public Optional<Medicine> getMedicineById(Long id) {
        log.info("🔍 === FETCHING FROM DATABASE - Medicine ID: {} ===", id);
        return medicineRepository.findById(id);
    }

    /**
     * Bán thuốc với Distributed Lock thủ công
     * Sử dụng Redis SET NX EX để tạo lock
     */
    @Transactional
    public String sellMedicine(Long id) {
        String lockKey = LOCK_KEY_PREFIX + id;
        String lockValue = UUID.randomUUID().toString();
        String threadName = Thread.currentThread().getName();

        long startTime = System.currentTimeMillis();
        boolean lockAcquired = false;

        try {
            // Thử lấy lock với timeout 3 giây
            while (!lockAcquired && (System.currentTimeMillis() - startTime) < MAX_WAIT_TIME) {
                // SET NX EX: Chỉ set nếu key chưa tồn tại và hết hạn sau 5 giây
                Boolean success = redisTemplate.opsForValue()
                        .setIfAbsent(lockKey, lockValue, Duration.ofSeconds(5));

                if (Boolean.TRUE.equals(success)) {
                    lockAcquired = true;
                    log.info("🔒 Thread {} - Đã lấy được lock cho medicine ID: {}", threadName, id);
                } else {
                    Thread.sleep(RETRY_INTERVAL);
                }
            }

            if (!lockAcquired) {
                log.warn("⚠️ Thread {} - Không thể lấy được lock cho medicine ID: {}", threadName, id);
                return "Hệ thống đang bận, vui lòng thử lại sau!";
            }

            // Kiểm tra tồn kho
            Optional<Medicine> optionalMedicine = medicineRepository.findById(id);
            if (optionalMedicine.isEmpty()) {
                return "Không tìm thấy thuốc!";
            }

            Medicine medicine = optionalMedicine.get();

            if (medicine.getQuantityInStock() <= 0) {
                log.warn("❌ Thread {} - Sản phẩm đã hết hàng!", threadName);
                return "Sản phẩm đã hết hàng!";
            }

            // Trừ số lượng
            medicine.setQuantityInStock(medicine.getQuantityInStock() - 1);
            medicine.updateStatusStock();

            // Lưu vào database
            medicineRepository.save(medicine);

            // Gửi alert
            String message = String.format("Đã bán 1 hộp %s, còn lại: %d",
                    medicine.getName(),
                    medicine.getQuantityInStock());
            alertPublisherService.sendAlert("SALE", message);

            log.info("✅ Thread {} - Thanh toán thành công thuốc: {}, còn lại: {}",
                    threadName, medicine.getName(), medicine.getQuantityInStock());

            clearCache(id);

            return String.format("Thanh toán thành công thuốc: %s", medicine.getName());

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "Lỗi hệ thống, vui lòng thử lại!";
        } catch (Exception e) {
            log.error("❌ Thread {} - Lỗi: {}", threadName, e.getMessage());
            return "Lỗi hệ thống: " + e.getMessage();
        } finally {
            // Giải phóng lock
            if (lockAcquired) {
                try {
                    String currentValue = (String) redisTemplate.opsForValue().get(lockKey);
                    if (lockValue.equals(currentValue)) {
                        redisTemplate.delete(lockKey);
                        log.info("🔓 Thread {} - Đã giải phóng lock", threadName);
                    }
                } catch (Exception e) {
                    log.error("❌ Thread {} - Lỗi giải phóng lock: {}", threadName, e.getMessage());
                }
            }
        }
    }

    @CacheEvict(value = "medicines", key = "#id")
    public void clearCache(Long id) {
        log.info("🗑️ Cache cleared for medicine ID: {}", id);
    }

    @Transactional
    public Medicine importMedicine(Long id, int quantity) {
        log.info("📦 IMPORTING - ID: {}, Quantity: {}", id, quantity);

        Optional<Medicine> optionalMedicine = medicineRepository.findById(id);
        if (optionalMedicine.isEmpty()) {
            throw new RuntimeException("Medicine not found");
        }

        Medicine medicine = optionalMedicine.get();
        medicine.setQuantityInStock(medicine.getQuantityInStock() + quantity);
        medicine.updateStatusStock();

        Medicine updatedMedicine = medicineRepository.save(medicine);

        String message = String.format("Đã nhập %d hộp %s", quantity, medicine.getName());
        alertPublisherService.sendAlert("IMPORT", message);

        clearCache(id);
        return updatedMedicine;
    }

    @Transactional
    public Medicine exportMedicine(Long id, int quantity) {
        log.info("📤 EXPORTING - ID: {}, Quantity: {}", id, quantity);

        Optional<Medicine> optionalMedicine = medicineRepository.findById(id);
        if (optionalMedicine.isEmpty()) {
            throw new RuntimeException("Medicine not found");
        }

        Medicine medicine = optionalMedicine.get();

        if (medicine.getQuantityInStock() < quantity) {
            throw new RuntimeException("Insufficient stock! Available: " + medicine.getQuantityInStock());
        }

        medicine.setQuantityInStock(medicine.getQuantityInStock() - quantity);
        medicine.updateStatusStock();

        Medicine updatedMedicine = medicineRepository.save(medicine);

        String message = String.format("Đã xuất %d hộp %s", quantity, medicine.getName());
        alertPublisherService.sendAlert("EXPORT", message);

        clearCache(id);
        return updatedMedicine;
    }

    @CacheEvict(value = "medicines", key = "#medicine.id")
    @Transactional
    public Medicine updateMedicine(Medicine medicine) {
        if (!medicineRepository.existsById(medicine.getId())) {
            throw new RuntimeException("Medicine not found");
        }
        return medicineRepository.save(medicine);
    }

    @CacheEvict(value = "medicines", key = "#id")
    @Transactional
    public void deleteMedicine(Long id) {
        medicineRepository.deleteById(id);
    }

    public Medicine createMedicine(Medicine medicine) {
        medicine.updateStatusStock();
        Medicine saved = medicineRepository.save(medicine);
        alertPublisherService.sendAlert("INFO", "Đã thêm mới thuốc: " + medicine.getName());
        return saved;
    }

    @CacheEvict(value = "medicines", allEntries = true)
    public void clearAllCache() {
        log.info("🗑️ CLEARING ALL CACHE");
    }
}