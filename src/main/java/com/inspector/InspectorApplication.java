package com.inspector;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Spring Boot Code Inspector — Main Application Entry Point
 *
 * <p>Key Spring Boot 3.3 / Java 21 features utilised:
 * <ul>
 *   <li>Virtual Threads (Project Loom) for async analysis tasks</li>
 *   <li>@ConfigurationPropertiesScan for type-safe external config binding</li>
 *   <li>@EnableAsync wired to a Virtual-Thread executor (see AsyncConfig)</li>
 *   <li>@EnableScheduling for token cleanup + subscription renewal jobs</li>
 * </ul>
 *
 * @author Spring Boot Inspector Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableAsync
@EnableScheduling
@ConfigurationPropertiesScan("com.inspector.config.properties")
public class InspectorApplication {

    public static void main(String[] args) {
        SpringApplication.run(InspectorApplication.class, args);
    }
}
