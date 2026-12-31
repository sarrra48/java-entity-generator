package com.javaentitygenerator.history.application.port.out;

import com.javaentitygenerator.history.domain.model.GenerationRecord;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface HistoryRepository {

    /** Insertion atomique : retourne false si l'identifiant existe déjà. */
    boolean saveIfAbsent(GenerationRecord generation);

    List<GenerationRecord> findLatest(int limit);

    Optional<GenerationRecord> findById(UUID eventId);
}
