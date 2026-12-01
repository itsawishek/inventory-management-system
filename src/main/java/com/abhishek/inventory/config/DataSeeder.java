package com.abhishek.inventory.config;

import com.abhishek.inventory.entity.Product;
import com.abhishek.inventory.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final ProductRepository productRepository;

    private static final String[] CATEGORIES = {
            "Wireless Mouse", "Mechanical Keyboard", "USB-C Hub", "NVMe SSD 1TB",
            "27-Inch Monitor", "Laptop Stand", "Noise-Cancelling Headset",
            "Webcam 4K", "Docking Station", "Ethernet Switch"
    };

    @Override
    public void run(String... args) {
        long existingCount = productRepository.count();
        if (existingCount >= 5000) {
            log.info("Database already contains {} SKUs. Skipping seeding.", existingCount);
            return;
        }

        int targetCount = 5050;
        int batchSize = 500;
        Random random = new Random(42);
        List<Product> batch = new ArrayList<>(batchSize);

        long startTime = System.currentTimeMillis();
        log.info("Seeding {} simulated product SKUs into MySQL...", targetCount);

        for (int i = (int) existingCount + 1; i <= targetCount; i++) {
            String category = CATEGORIES[i % CATEGORIES.length];
            Product product = new Product();
            product.setName(category + " - Model " + i);
            product.setSku(String.format("SKU-%05d", i));
            product.setPrice(Math.round((15.0 + (485.0 * random.nextDouble())) * 100.0) / 100.0);
            product.setQuantity(5 + random.nextInt(196));

            batch.add(product);

            if (batch.size() == batchSize) {
                productRepository.saveAll(batch);
                batch.clear();
            }
        }

        if (!batch.isEmpty()) {
            productRepository.saveAll(batch);
        }

        long elapsed = System.currentTimeMillis() - startTime;
        log.info("Successfully seeded {} product SKUs in {} ms.", productRepository.count(), elapsed);
    }
}