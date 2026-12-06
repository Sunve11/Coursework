package com.example.coursework.dto;

import com.example.coursework.model.RentalStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Юнит-тест двоичной сериализации: список снимков аренд записывается через
 * ObjectOutputStream и читается обратно через ObjectInputStream — данные
 * должны совпасть (круговая проверка). Spring-контекст и БД не нужны.
 */
class RentalSnapshotTest {

    @Test
    void writeAndReadBackKeepsData() throws Exception {
        RentalSnapshot camry = RentalSnapshot.builder()
                .id(7L).client("client")
                .brand("Toyota").model("Camry").licensePlate("1111 AB-4")
                .startDate(LocalDate.of(2026, 12, 1)).endDate(LocalDate.of(2026, 12, 4))
                .totalPrice(new BigDecimal("165.00")).status(RentalStatus.ACTIVE)
                .build();
        RentalSnapshot rio = RentalSnapshot.builder()
                .id(8L).client("denis")
                .brand("Kia").model("Rio").licensePlate("2222 BE-4")
                .startDate(LocalDate.of(2026, 12, 10)).endDate(LocalDate.of(2026, 12, 11))
                .totalPrice(new BigDecimal("35.00")).status(RentalStatus.PENDING)
                .build();

        byte[] bytes = RentalSnapshot.toBytes(List.of(camry, rio));

        // Это двоичный формат Java Serialization: сигнатура AC ED 00 05 в начале
        // и полное имя класса внутри потока
        assertEquals(0xACED0005, ByteBuffer.wrap(bytes).getInt());
        assertTrue(new String(bytes, StandardCharsets.ISO_8859_1).contains(RentalSnapshot.class.getName()));

        assertEquals(List.of(camry, rio), RentalSnapshot.fromBytes(bytes));
    }
}
