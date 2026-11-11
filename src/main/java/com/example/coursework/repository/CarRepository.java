package com.example.coursework.repository;

import com.example.coursework.model.Car;
import com.example.coursework.model.CarStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface CarRepository extends JpaRepository<Car, Long> {

    List<Car> findByStatusOrderByBrandAsc(CarStatus status);

    List<Car> findByStatusInOrderByBrandAsc(Collection<CarStatus> statuses);

    boolean existsByLicensePlateIgnoreCase(String licensePlate);

    boolean existsByLicensePlateIgnoreCaseAndIdNot(String licensePlate, Long id);

    /** Поиск демо-машины по марке и модели (миграция номеров без потери id). */
    Optional<Car> findByBrandAndModelIgnoreCase(String brand, String model);

    /**
     * Поиск по марке, модели или госномеру без учёта регистра.
     */
    @Query("""
            select c from Car c
            where lower(c.brand) like lower(concat('%', :query, '%'))
               or lower(c.model) like lower(concat('%', :query, '%'))
               or lower(c.licensePlate) like lower(concat('%', :query, '%'))
            order by c.brand, c.model
            """)
    List<Car> search(@Param("query") String query);
}
