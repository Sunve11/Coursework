package com.example.coursework.repository;

import com.example.coursework.model.Rental;
import com.example.coursework.model.RentalStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

@Repository
public interface RentalRepository extends JpaRepository<Rental, Long> {

    List<Rental> findByClientIdOrderByStartDateDesc(Long clientId);

    List<Rental> findByStatusOrderByStartDateDesc(RentalStatus status);

    List<Rental> findAllByOrderByStartDateDesc();

    boolean existsByCarId(Long carId);

    boolean existsByClientId(Long clientId);

    // ---------- Статистика личного кабинета ----------

    long countByClientId(Long clientId);

    long countByClientIdAndStatus(Long clientId, RentalStatus status);

    /** Суммарно потрачено клиентом по подтверждённым арендам (ACTIVE + COMPLETED). */
    @Query("""
            select coalesce(sum(r.totalPrice), 0) from Rental r
            where r.client.id = :clientId
              and r.status in :statuses
            """)
    BigDecimal sumSpentByClient(@Param("clientId") Long clientId,
                                @Param("statuses") Collection<RentalStatus> statuses);

    /**
     * Заняты ли у машины даты, пересекающиеся с периодом [startDate, endDate]:
     * существующая подтверждённая аренда накладывается, если её начало
     * не позже конца нового периода и её конец не раньше начала нового.
     */
    boolean existsByCarIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            Long carId, RentalStatus status, LocalDate startDate, LocalDate endDate);

    /** То же, но исключая конкретную аренду (при подтверждении самой заявки). */
    boolean existsByCarIdAndStatusAndStartDateLessThanEqualAndEndDateGreaterThanEqualAndIdNot(
            Long carId, RentalStatus status, LocalDate startDate, LocalDate endDate, Long id);

    /** id машин, у которых подтверждённая аренда покрывает указанную дату (заняты сейчас). */
    @Query("""
            select r.car.id from Rental r
            where r.status = :status
              and r.startDate <= :today
              and r.endDate >= :today
            """)
    List<Long> findCarIdsBusyOn(@Param("status") RentalStatus status, @Param("today") LocalDate today);
}
