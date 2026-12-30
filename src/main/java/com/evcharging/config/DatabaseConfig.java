package com.evcharging.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * Configures Spring Data JPA repositories and declarative database transaction management.
 * Connection pooling (HikariCP) and MySQL 8 JDBC connectivity are configured in application.properties.
 */
@Configuration
@EnableJpaRepositories(basePackages = "com.evcharging.repository")
@EnableTransactionManagement
public class DatabaseConfig {
}
