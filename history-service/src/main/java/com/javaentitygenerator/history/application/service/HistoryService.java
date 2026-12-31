package com.javaentitygenerator.history.application.service;

import com.javaentitygenerator.history.application.port.in.QueryHistoryUseCase;
import com.javaentitygenerator.history.application.port.in.RecordGenerationUseCase;
import com.javaentitygenerator.history.application.port.out.HistoryRepository;
import com.javaentitygenerator.history.domain.model.GenerationRecord;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class HistoryService implements RecordGenerationUseCase, QueryHistoryUseCase {

    static final int MAX_LIMIT = 500;

    private final HistoryRepository repository;

    public HistoryService(HistoryRepository repository) {
        this.repository = repository;
    }

    @Override
    public boolean record(GenerationRecord generation) {
        return repository.saveIfAbsent(generation);
    }

    @Override
    public List<GenerationRecord> latest(int limit) {
        return repository.findLatest(Math.clamp(limit, 1, MAX_LIMIT));
    }

    @Override
    public Optional<GenerationRecord> findById(UUID eventId) {
        return repository.findById(eventId);
    }
}
