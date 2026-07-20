package com.saga.inventory.service;

import com.saga.inventory.domain.ProcessedEvent;
import com.saga.inventory.repository.ProcessedEventRepository;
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
