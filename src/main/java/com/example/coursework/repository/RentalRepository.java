package com.example.coursework.repository;

import com.example.coursework.model.Rental;
import com.example.coursework.model.RentalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RentalRepository extends JpaRepository<Rental, Long> {

    List<Rental> findByClientIdOrderByStartDateDesc(Long clientId);

    List<Rental> findByStatusOrderByStartDateDesc(RentalStatus status);

    List<Rental> findAllByOrderByStartDateDesc();

    boolean existsByCarId(Long carId);

    boolean existsByClientId(Long clientId);
}
