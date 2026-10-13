package com.example.coursework.repository;

import com.example.coursework.model.RepairRequest;
import com.example.coursework.model.RepairStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;

@Repository
public interface RepairRequestRepository extends JpaRepository<RepairRequest, Long> {

    List<RepairRequest> findAllByOrderByCreatedAtDesc();

    boolean existsByCarId(Long carId);

    /** Есть ли у автомобиля ещё незакрытые заявки (NEW или IN_PROGRESS). */
    boolean existsByCarIdAndStatusIn(Long carId, Collection<RepairStatus> statuses);
}
