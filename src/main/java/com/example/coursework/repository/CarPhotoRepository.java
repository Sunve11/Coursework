package com.example.coursework.repository;

import com.example.coursework.model.CarPhoto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CarPhotoRepository extends JpaRepository<CarPhoto, Long> {

    List<CarPhoto> findByCarIdOrderByPositionAsc(Long carId);
}
