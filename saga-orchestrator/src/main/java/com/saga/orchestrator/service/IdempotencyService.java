package com.saga.orchestrator.service;

import com.saga.orchestrator.domain.ProcessedEvent;
import com.saga.orchestrator.repository.ProcessedEventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class IdempotencyService {
    private final ProcessedEventRepository processedEventRepository;

    public boolean isProcessed(String eventId) {
        return processedEventRepository.existsById(eventId);
    }

    public void markProcessed(String eventId) {
        processedEventRepository.save(ProcessedEvent.of(eventId));
    }
}
