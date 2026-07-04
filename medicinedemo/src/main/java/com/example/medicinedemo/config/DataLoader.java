package com.example.medicinedemo.config;

import com.example.medicinedemo.entity.Medicine;
import com.example.medicinedemo.repository.MedicineRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataLoader implements CommandLineRunner {

    private final MedicineRepository medicineRepository;

    @Override
    public void run(String... args) {
        if (medicineRepository.count() == 0) {
            log.info("📊 Creating sample medicines...");

            Medicine med1 = new Medicine();
            med1.setName("Panadol");
            med1.setActiveIngredient("Paracetamol");
            med1.setManufacturer("ABC Pharma");
            med1.setPrice(new BigDecimal("5.99"));
            med1.setDescription("Pain reliever and fever reducer");
            med1.setQuantityInStock(1);
            med1.updateStatusStock();

            Medicine med2 = new Medicine();
            med2.setName("Amoxicillin 250mg");
            med2.setActiveIngredient("Amoxicillin");
            med2.setManufacturer("XYZ Labs");
            med2.setPrice(new BigDecimal("12.50"));
            med2.setDescription("Antibiotic for bacterial infections");
            med2.setQuantityInStock(50);
            med2.updateStatusStock();

            Medicine med3 = new Medicine();
            med3.setName("Ibuprofen 200mg");
            med3.setActiveIngredient("Ibuprofen");
            med3.setManufacturer("HealthCare Co");
            med3.setPrice(new BigDecimal("7.99"));
            med3.setDescription("Anti-inflammatory pain reliever");
            med3.setQuantityInStock(75);
            med3.updateStatusStock();

            medicineRepository.save(med1);
            medicineRepository.save(med2);
            medicineRepository.save(med3);

            log.info("✅ Sample medicines created successfully!");
            log.info("📋 Medicine IDs: 1, 2, 3");
            log.info("⚠️ Medicine ID 1 (Panadol) chỉ có 1 sản phẩm để test race condition!");
        } else {
            log.info("📊 Sample data already exists. Count: {}", medicineRepository.count());
        }
    }
}