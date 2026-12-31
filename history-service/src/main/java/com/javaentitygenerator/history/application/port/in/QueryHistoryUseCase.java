package com.javaentitygenerator.history.application.port.in;

import com.javaentitygenerator.history.domain.model.GenerationRecord;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface QueryHistoryUseCase {

    /** Les générations les plus récentes d'abord. */
    List<GenerationRecord> latest(int limit);

    Optional<GenerationRecord> findById(UUID eventId);
}
