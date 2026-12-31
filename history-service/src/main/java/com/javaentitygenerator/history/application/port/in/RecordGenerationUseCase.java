package com.javaentitygenerator.history.application.port.in;

import com.javaentitygenerator.history.domain.model.GenerationRecord;

public interface RecordGenerationUseCase {

    /** @return false si cet événement avait déjà été enregistré */
    boolean record(GenerationRecord generation);
}
