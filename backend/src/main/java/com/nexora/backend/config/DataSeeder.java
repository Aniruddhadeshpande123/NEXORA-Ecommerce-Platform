package com.nexora.backend.config;

import com.nexora.backend.entity.Product;
import com.nexora.backend.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
@ConditionalOnProperty(name = "nexora.seed-data", havingValue = "true")
public class DataSeeder implements CommandLineRunner {

    private static final Logger log =
            LoggerFactory.getLogger(DataSeeder.class);

    private final ProductRepository productRepository;

    public DataSeeder(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public void run(String... args) {

        if (productRepository.count() > 0) {
            log.info("Products already exist - skipping seeding.");
            return;
        }

        List<Product> products = List.of(

                // ================= SMARTPHONES =================

                product("Apple iPhone 16 Pro Max", "Apple",
                        "smartphones", "134900", "144900",
                        4.9, 2840, 25, "Premium", true,
                        "Premium titanium smartphone with A18 Pro chip, Super Retina XDR display and advanced camera system."),

                product("Samsung Galaxy S25 Ultra", "Samsung",
                        "smartphones", "119999", "129999",
                        4.8, 1950, 30, "Bestseller", true,
                        "Flagship smartphone with Galaxy AI, AMOLED display, S Pen and advanced zoom photography."),

                product("Xiaomi 15", "Xiaomi",
                        "smartphones", "64999", "69999",
                        4.6, 860, 45, null, false,
                        "Flagship smartphone with Snapdragon performance and Leica camera technology."),

                product("OnePlus 13", "OnePlus",
                        "smartphones", "69999", "74999",
                        4.7, 1240, 35, "Trending", true,
                        "High-performance smartphone with AMOLED display and fast charging."),

                product("Google Pixel 9 Pro", "Google",
                        "smartphones", "99999", "109999",
                        4.7, 920, 20, null, false,
                        "Google AI-powered smartphone with advanced computational photography."),

                product("Motorola Edge 50 Ultra", "Motorola",
                        "smartphones", "49999", "59999",
                        4.5, 780, 40, null, false,
                        "Premium Android smartphone with curved display and fast charging."),

                // ================= LAPTOPS =================

                product("HP Spectre x360", "HP",
                        "laptops", "139999", "159999",
                        4.7, 640, 15, "Premium", false,
                        "Premium convertible touchscreen laptop for productivity and creativity."),

                product("ASUS ROG Strix G16", "ASUS",
                        "laptops", "149990", "169990",
                        4.8, 890, 18, "Gaming", true,
                        "High-performance gaming laptop with dedicated RTX graphics and advanced cooling."),

                product("Acer Predator Helios Neo 16", "Acer",
                        "laptops", "119990", "139990",
                        4.7, 760, 22, "Bestseller", true,
                        "Powerful Predator gaming laptop with high-refresh-rate display and RTX graphics."),

                product("Lenovo Legion 5", "Lenovo",
                        "laptops", "109990", "129990",
                        4.6, 680, 25, null, false,
                        "Performance gaming laptop designed for gaming, programming and multitasking."),

                product("Dell XPS 14", "Dell",
                        "laptops", "159990", "179990",
                        4.7, 420, 12, "Premium", false,
                        "Premium compact laptop with elegant design and high-resolution display."),

                product("Apple MacBook Air M4", "Apple",
                        "laptops", "99900", "109900",
                        4.9, 2100, 30, "Trending", true,
                        "Thin and lightweight MacBook powered by the Apple M4 chip."),

                // ================= AUDIO =================

                product("Sony WH-1000XM5", "Sony",
                        "audio", "26990", "34990",
                        4.8, 3200, 45, "Bestseller", true,
                        "Premium wireless headphones with active noise cancellation and immersive sound."),

                product("JBL Charge 5", "JBL",
                        "audio", "12999", "16999",
                        4.7, 2400, 60, null, false,
                        "Portable waterproof Bluetooth speaker with powerful bass."),

                product("boAt Rockerz 450", "boAt",
                        "audio", "1499", "2990",
                        4.3, 5400, 150, "Best Value", false,
                        "Affordable wireless headphones with comfortable ear cushions."),

                product("Bose QuietComfort Ultra", "Bose",
                        "audio", "35900", "39900",
                        4.9, 950, 20, "Premium", false,
                        "Premium noise-cancelling headphones with immersive audio."),

                product("Sennheiser Momentum 4", "Sennheiser",
                        "audio", "24990", "34990",
                        4.7, 840, 30, null, false,
                        "Wireless headphones with detailed sound and long battery life."),

                product("Apple AirPods Pro 2", "Apple",
                        "audio", "21900", "24900",
                        4.8, 4200, 75, "Trending", true,
                        "Wireless earbuds with active noise cancellation and spatial audio."),

                // ================= WEARABLES =================

                product("Apple Watch Ultra 2", "Apple",
                        "wearables", "79900", "89900",
                        4.9, 1350, 20, "Premium", true,
                        "Rugged titanium smartwatch with advanced fitness and outdoor tracking."),

                product("Samsung Galaxy Watch Ultra", "Samsung",
                        "wearables", "54999", "59999",
                        4.7, 890, 30, null, false,
                        "Advanced smartwatch with fitness monitoring and outdoor features."),

                product("Garmin Fenix 8", "Garmin",
                        "wearables", "89990", "99990",
                        4.8, 450, 15, "Premium", false,
                        "Multisport GPS smartwatch designed for athletes and outdoor adventures."),

                product("Noise ColorFit Pro 5", "Noise",
                        "wearables", "3999", "5999",
                        4.3, 3500, 120, "Best Value", false,
                        "Affordable smartwatch with fitness tracking and AMOLED display."),

                product("Fitbit Charge 6", "Fitbit",
                        "wearables", "12999", "14999",
                        4.5, 1600, 45, null, false,
                        "Compact fitness tracker with activity and wellness monitoring."),

                product("Amazfit Balance", "Amazfit",
                        "wearables", "19999", "24999",
                        4.6, 980, 40, null, false,
                        "Stylish smartwatch with fitness tracking and long battery life."),

                // ================= CAMERAS =================

                product("Canon EOS R6 Mark II", "Canon",
                        "cameras", "189990", "219990",
                        4.9, 620, 10, "Premium", true,
                        "Full-frame mirrorless camera for professional photography and video."),

                product("Sony Alpha A7 IV", "Sony",
                        "cameras", "199990", "229990",
                        4.9, 850, 12, "Bestseller", false,
                        "Hybrid full-frame mirrorless camera with advanced autofocus."),

                product("Nikon Z6 III", "Nikon",
                        "cameras", "209990", "229990",
                        4.8, 420, 10, null, false,
                        "Advanced full-frame mirrorless camera for photography and filmmaking."),

                product("GoPro HERO13 Black", "GoPro",
                        "cameras", "39990", "44990",
                        4.7, 1700, 35, "Trending", false,
                        "Waterproof action camera with high-resolution video and stabilization."),

                product("Fujifilm X-T5", "Fujifilm",
                        "cameras", "149999", "169999",
                        4.8, 570, 15, null, false,
                        "Compact mirrorless camera with high-resolution sensor and classic controls."),

                product("DJI Osmo Action 5 Pro", "DJI",
                        "cameras", "34990", "39990",
                        4.7, 920, 30, null, false,
                        "Compact action camera with advanced stabilization and dual displays."),

                // ================= HOME & LIVING =================

                product("Philips Air Fryer", "Philips",
                        "home-living", "8999", "12999",
                        4.6, 2800, 65, "Bestseller", false,
                        "Versatile air fryer designed for convenient everyday cooking."),

                product("Dyson V15 Detect", "Dyson",
                        "home-living", "52900", "62900",
                        4.8, 980, 20, "Premium", true,
                        "Advanced cordless vacuum cleaner with dust detection technology."),

                product("Xiaomi Smart Air Purifier 4", "Xiaomi",
                        "home-living", "14999", "19999",
                        4.6, 1800, 45, null, false,
                        "Smart air purifier with air quality monitoring and app connectivity."),

                product("Amazon Echo Dot", "Amazon",
                        "home-living", "4499", "5999",
                        4.5, 6200, 100, "Best Value", false,
                        "Compact smart speaker with Alexa voice assistant."),

                product("Samsung 55-inch Crystal UHD Smart TV", "Samsung",
                        "home-living", "44999", "59999",
                        4.7, 1900, 25, null, false,
                        "55-inch 4K smart television with vivid colours and streaming applications."),

                product("LG OLED C4 55-inch TV", "LG",
                        "home-living", "119990", "149990",
                        4.9, 780, 15, "Premium", false,
                        "Premium OLED television with deep blacks and cinematic picture quality.")
        );

        productRepository.saveAll(products);

        log.info("Successfully inserted {} NEXORA products.",
                products.size());
    }

    private Product product(
            String name,
            String brand,
            String category,
            String price,
            String originalPrice,
            double rating,
            int reviewCount,
            int stock,
            String badge,
            boolean featured,
            String description) {

        Product p = new Product();

        p.setName(name);
        p.setBrand(brand);
        p.setCategory(category);
        p.setPrice(new BigDecimal(price));

        p.setOriginalPrice(
                originalPrice == null
                        ? null
                        : new BigDecimal(originalPrice)
        );

        p.setRating(rating);
        p.setReviewCount(reviewCount);
        p.setStock(stock);
        p.setBadge(badge);
        p.setFeatured(featured);
        p.setDescription(description);
        p.setImageUrl(imagePath(name));

        return p;
    }

    private String imagePath(String name) {
        return switch (name) {
            case "Apple iPhone 16 Pro Max" -> "/images/products/smartphones/iphone-16-pro-max.avif";
            case "Samsung Galaxy S25 Ultra" -> "/images/products/smartphones/samsung-s25-ultra.jpeg";
            case "Xiaomi 15" -> "/images/products/smartphones/xiaomi-15.jpeg";
            case "OnePlus 13" -> "/images/products/smartphones/oneplus-13.png";
            case "Google Pixel 9 Pro" -> "/images/products/smartphones/google-pixel-9-pro.jpeg";
            case "Motorola Edge 50 Ultra" -> "/images/products/smartphones/motorola-edge-50-ultra.png";
            case "HP Spectre x360" -> "/images/products/laptops/hp-spectre-x360.webp";
            case "ASUS ROG Strix G16" -> "/images/products/laptops/asus-rog-strix-g16.jpeg";
            case "Acer Predator Helios Neo 16" -> "/images/products/laptops/acer-predator-helios-neo-16.jpeg";
            case "Lenovo Legion 5" -> "/images/products/laptops/lenovo-legion-5.jpg";
            case "Dell XPS 14" -> "/images/products/laptops/dell-xps-14.jpeg";
            case "Apple MacBook Air M4" -> "/images/products/laptops/macbook-air-m4.jpg";
            case "Sony WH-1000XM5" -> "/images/products/audio/sony-wh-1000xm5.jpg";
            case "JBL Charge 5" -> "/images/products/audio/jbl-charge-5.png";
            case "boAt Rockerz 450" -> "/images/products/audio/boat-rockerz-450.webp";
            case "Bose QuietComfort Ultra" -> "/images/products/audio/bose-quietcomfort-ultra.jpg";
            case "Sennheiser Momentum 4" -> "/images/products/audio/sennheiser-momentum-4.jpg";
            case "Apple AirPods Pro 2" -> "/images/products/audio/apple-airpods-pro-2.jpeg";
            case "Apple Watch Ultra 2" -> "/images/products/wearables/apple-watch-ultra-2.jpg";
            case "Samsung Galaxy Watch Ultra" -> "/images/products/wearables/samsung-galaxy-watch-ultra.jpg";
            case "Garmin Fenix 8" -> "/images/products/wearables/garmin-fenix-8.jpg";
            case "Noise ColorFit Pro 5" -> "/images/products/wearables/noise-colorfit-pro-5.jpg";
            case "Fitbit Charge 6" -> "/images/products/wearables/fitbit-charge-6.webp";
            case "Amazfit Balance" -> "/images/products/wearables/amazfit-balance.webp";
            case "Canon EOS R6 Mark II" -> "/images/products/cameras/canon-eos-r6-mark-ii.webp";
            case "Sony Alpha A7 IV" -> "/images/products/cameras/sony-alpha-a7-iv.jpeg";
            case "Nikon Z6 III" -> "/images/products/cameras/nikon-z6-iii.jpg";
            case "GoPro HERO13 Black" -> "/images/products/cameras/gopro-hero13-black.jpg";
            case "Fujifilm X-T5" -> "/images/products/cameras/fujifilm-x-t5.jpeg";
            case "DJI Osmo Action 5 Pro" -> "/images/products/cameras/dji-osmo-action-5-pro.jpeg";
            case "Philips Air Fryer" -> "/images/products/home-living/philips-air-fryer.jpg";
            case "Dyson V15 Detect" -> "/images/products/home-living/dyson-v15-detect.jpg";
            case "Xiaomi Smart Air Purifier 4" -> "/images/products/home-living/xiaomi-smart-air-purifier-4.png";
            case "Amazon Echo Dot" -> "/images/products/home-living/amazon-echo-dot.jpg";
            case "Samsung 55-inch Crystal UHD Smart TV" -> "/images/products/home-living/samsung-55-crystal-uhd.avif";
            case "LG OLED C4 55-inch TV" -> "/images/products/home-living/lg-oled-c4-55.webp";
            default -> null;
        };
    }
}
