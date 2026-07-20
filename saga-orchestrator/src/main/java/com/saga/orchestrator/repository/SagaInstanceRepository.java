package com.saga.orchestrator.repository;

import com.saga.orchestrator.domain.SagaInstance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SagaInstanceRepository extends JpaRepository<SagaInstance, Long> {
    Optional<SagaInstance> findByOrderId(String orderId);
}
