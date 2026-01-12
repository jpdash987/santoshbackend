package com.doctorportal.config;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class FlywayDebugConfig {


    @Value("${spring.flyway.database-type:NOT_SET}")
    private String flywayDatabaseType;

    @PostConstruct
    public void logFlywayDbType() {
        System.out.println("DEBUG spring.flyway.database-type = " + flywayDatabaseType);


    }
}