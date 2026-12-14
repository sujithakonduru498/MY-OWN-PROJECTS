package com.school.placement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.school")
public class PlacementFeeApplication {
    public static void main(String[] args) {
        SpringApplication.run(PlacementFeeApplication.class, args);
    }
}
