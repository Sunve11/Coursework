package com.example.coursework.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Автомобиль автопарка. Госномер уникален на уровне БД.
 */
@Entity
@Table(name = "cars", uniqueConstraints = {
        @UniqueConstraint(name = "uk_cars_license_plate", columnNames = "license_plate")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Car {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String brand;

    @Column(nullable = false, length = 50)
    private String model;

    /** Государственный регистрационный номер, формат А123ВС77. */
    @Column(name = "license_plate", nullable = false, length = 15)
    private String licensePlate;

    /** Цена аренды за сутки, в долларах США. */
    @Column(name = "price_per_day", nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerDay;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private CarStatus status = CarStatus.AVAILABLE;

    /** Путь к фотографии автомобиля, например /img/cars/toyota-camry.svg. */
    @Column(name = "photo_url", length = 255)
    private String photoUrl;
}
