package tn.tunisiacoverage;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * TunisiaCoverage — Fibre & 5G coverage checker for Tunisia.
 *
 * Spring Boot entry point.
 * Start with:  mvn spring-boot:run
 * Then open:   http://localhost:8080
 *
 * API endpoints:
 *   POST  /api/verifier   {"adresse": "Tunis"}
 *   GET   /api/zones
 *   GET   /api/stats
 */
@SpringBootApplication
public class TunisiaCoverageApplication {

    public static void main(String[] args) {
        SpringApplication.run(TunisiaCoverageApplication.class, args);
    }
}
