package com.javaentitygenerator.history.application.config;

import com.javaentitygenerator.history.application.port.out.HistoryRepository;
import com.javaentitygenerator.history.application.service.HistoryService;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ApplicationConfig {

    @Bean
    public HistoryService historyService(HistoryRepository repository) {
        return new HistoryService(repository);
    }
}
