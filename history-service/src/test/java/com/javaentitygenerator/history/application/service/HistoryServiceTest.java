package com.javaentitygenerator.history.application.service;

import com.javaentitygenerator.history.application.port.out.HistoryRepository;

import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class HistoryServiceTest {

    private final HistoryRepository repository = mock(HistoryRepository.class);
    private final HistoryService service = new HistoryService(repository);

    @Test
    void shouldBoundTheRequestedLimit() {
        service.latest(-3);
        service.latest(100_000);

        verify(repository).findLatest(1);
        verify(repository).findLatest(HistoryService.MAX_LIMIT);
    }
}
