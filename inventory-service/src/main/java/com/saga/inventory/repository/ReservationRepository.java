package com.saga.inventory.repository;

import com.saga.inventory.domain.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
    boolean existsByOrderId(String orderId);
    List<Reservation> findAllByOrderId(String orderId);
}
