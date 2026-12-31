package com.javaentitygenerator.history.infrastructure.adapter.in.kafka;

import com.javaentitygenerator.history.application.port.out.HistoryStorageException;

import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

/**
 * Stratégie d'erreur :
 * événement invalide : Dead Letter Topic immédiatement ;
 * base indisponible : nouvelle tentative toutes les 5 s, sans limite ;
 * autre erreur : 3 nouvelles tentatives puis Dead Letter Topic.
 */
@Configuration
public class KafkaConsumerConfig {

    @Bean
    public NewTopic entityGeneratedTopic(@Value("${app.kafka.topic}") String topic) {
        return new NewTopic(topic, 1, (short) 1);
    }

    @Bean
    public NewTopic deadLetterTopic(@Value("${app.kafka.dead-letter-topic}") String topic) {
        return new NewTopic(topic, 1, (short) 1);
    }

    @Bean
    public DefaultErrorHandler kafkaErrorHandler(
            KafkaTemplate<String, String> kafkaTemplate,
            @Value("${app.kafka.dead-letter-topic}") String deadLetterTopic) {

        var recoverer = new DeadLetterPublishingRecoverer(
                kafkaTemplate,
                (record, error) -> new TopicPartition(deadLetterTopic, 0));

        var handler = new DefaultErrorHandler(recoverer, new FixedBackOff(1000, 3));
        handler.addNotRetryableExceptions(InvalidEventException.class);
        handler.setBackOffFunction((record, error) -> isStorageFailure(error)
                ? new FixedBackOff(5000, FixedBackOff.UNLIMITED_ATTEMPTS)
                : null);
        return handler;
    }

    static boolean isStorageFailure(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof HistoryStorageException) {
                return true;
            }
        }
        return false;
    }
}
