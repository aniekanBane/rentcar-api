package com.rentcar.persistence.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Configuration class for enabling JPA auditing in the application. This class is annotated with {@code @Configuration}
 * to indicate that it is a source of bean definitions, and {@code @EnableJpaAuditing} to enable JPA auditing features.
 */
@Configuration(proxyBeanMethods = false)
@EnableJpaAuditing
public class JpaAuditingConfig {}
