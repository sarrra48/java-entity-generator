package com.javaentitygenerator.application.config;

import com.javaentitygenerator.application.port.out.EntityGeneratedEventPublisher;
import com.javaentitygenerator.application.service.GenerateEntityService;
import com.javaentitygenerator.domain.service.EntityGenerator;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationConfig {

    @Bean
    public EntityGenerator entityGenerator() {
        return new EntityGenerator();
    }

    @Bean
    public GenerateEntityService generateEntityService(
            EntityGenerator entityGenerator,
            EntityGeneratedEventPublisher eventPublisher) {

        return new GenerateEntityService(entityGenerator, eventPublisher);
    }
}
