package io.github.enzobbom.remp.central;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Central application: consumes MonitoringEvents from Kafka, validates them, and persists the accepted ones in PostgreSQL.
 */
@SpringBootApplication
public class CentralApplication {

    public static void main(String[] args) {
        SpringApplication.run(CentralApplication.class, args);
    }
}
