package com.saga.order.service;

import com.saga.order.domain.ProcessedEvent;
import com.saga.order.repository.ProcessedEventRepository;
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
