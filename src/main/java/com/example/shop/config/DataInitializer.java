package com.example.shop.config;

import com.example.shop.model.Product;
import com.example.shop.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;

/**
 * 种子数据：首次启动时插入演示商品
 */
@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner loadData(ProductRepository productRepository) {
        return args -> {
            if (productRepository.count() > 0) {
                return;
            }
            productRepository.save(new Product("iPhone 15 Pro", "6.1 英寸超视网膜 XDR 屏，A17 Pro 芯片，钛金属边框", new BigDecimal("7999.00"), 50, "📱"));
            productRepository.save(new Product("MacBook Pro 14", "14 英寸 Liquid 视网膜 XDR 屏，M3 Pro 芯片，续航 18 小时", new BigDecimal("14999.00"), 20, "💻"));
            productRepository.save(new Product("小米 14", "骁龙 8 Gen 3，徕卡光学镜头，16GB+512GB", new BigDecimal("4299.00"), 80, "📸"));
            productRepository.save(new Product("Apple Watch Series 9", "全天候视网膜屏，S9 双核芯片，血氧与心率监测", new BigDecimal("2999.00"), 60, "⌚"));
            productRepository.save(new Product("索尼 WH-1000XM5", "行业标杆降噪，30 小时续航，头戴式无线耳机", new BigDecimal("2499.00"), 40, "🎧"));
            productRepository.save(new Product("耐克 Air Max 270", "经典气垫跑鞋，网眼鞋面透气舒适，多色可选", new BigDecimal("899.00"), 100, "👟"));
            productRepository.save(new Product("戴森 V12 无绳吸尘器", "激光探测灰尘，180AW 强劲吸力，续航 60 分钟", new BigDecimal("3699.00"), 15, "🧹"));
            productRepository.save(new Product("乐高 千年隼号", "7541 颗粒，附展示支架与专属铭牌", new BigDecimal("1699.00"), 10, "🧩"));
        };
    }
}
