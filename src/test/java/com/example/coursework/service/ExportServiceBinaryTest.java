package com.example.coursework.service;

import com.example.coursework.dto.RentalSnapshot;
import com.example.coursework.model.Car;
import com.example.coursework.model.Rental;
import com.example.coursework.model.RentalStatus;
import com.example.coursework.model.Role;
import com.example.coursework.model.User;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Юнит-тест двоичной выгрузки аренд: сущности превращаются в снимки,
 * сериализуются в байты и читаются обратно с теми же данными.
 * Репозитории не нужны (метод работает только с переданными сущностями).
 */
class ExportServiceBinaryTest {

    @Test
    void rentalsAreSerializedWithTheirData() throws Exception {
        Rental rental = Rental.builder()
                .id(9L)
                .client(User.builder().id(3L).username("client").role(Role.CLIENT).build())
                .car(Car.builder().id(13L).brand("Toyota").model("Camry").licensePlate("1111 AB-4").build())
                .startDate(LocalDate.of(2026, 12, 1)).endDate(LocalDate.of(2026, 12, 3))
                .totalPrice(new BigDecimal("110.00")).status(RentalStatus.ACTIVE)
                .build();
        ExportService service = new ExportService(null, null, null);

        byte[] bytes = service.rentalsBinary(List.of(rental));

        assertTrue(new String(bytes, StandardCharsets.ISO_8859_1).contains(RentalSnapshot.class.getName()));
        RentalSnapshot snapshot = RentalSnapshot.fromBytes(bytes).get(0);
        assertEquals(9L, snapshot.getId());
        assertEquals("client", snapshot.getClient());
        assertEquals("Toyota", snapshot.getBrand());
        assertEquals("Camry", snapshot.getModel());
        assertEquals("1111 AB-4", snapshot.getLicensePlate());
        assertEquals(LocalDate.of(2026, 12, 1), snapshot.getStartDate());
        assertEquals(LocalDate.of(2026, 12, 3), snapshot.getEndDate());
        assertEquals(new BigDecimal("110.00"), snapshot.getTotalPrice());
        assertEquals(RentalStatus.ACTIVE, snapshot.getStatus());
    }
}
