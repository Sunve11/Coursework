package com.example.coursework.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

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

    /** Год выпуска. */
    @Column(name = "release_year")
    private Integer releaseYear;

    /** Комплектация (например, Comfort или Luxe). */
    @Column(name = "trim_level", length = 50)
    private String trimLevel;

    /** Государственный регистрационный номер, белорусский формат 5767 KM-4. */
    @Column(name = "license_plate", nullable = false, length = 15)
    private String licensePlate;

    /** Цена аренды за сутки, в долларах США. */
    @Column(name = "price_per_day", nullable = false, precision = 10, scale = 2)
    private BigDecimal pricePerDay;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private CarStatus status = CarStatus.AVAILABLE;

    /** Главное фото (показывается в каталоге и на главной странице). */
    @Column(name = "photo_url", length = 255)
    private String photoUrl;

    /** Объём двигателя, литры (например 2.5). */
    @Column(name = "engine_volume", precision = 2, scale = 1)
    private BigDecimal engineVolume;

    /** Тип привода: передний, задний, полный. */
    @Enumerated(EnumType.STRING)
    @Column(name = "drive_type", length = 15)
    private DriveType driveType;

    /** Коробка передач: автомат, механика, вариатор. */
    @Enumerated(EnumType.STRING)
    @Column(name = "transmission", length = 15)
    private Transmission transmission;

    /** Тип топлива: бензин, дизель, гибрид, электро. */
    @Enumerated(EnumType.STRING)
    @Column(name = "fuel_type", length = 15)
    private FuelType fuelType;

    /** Дополнительные фотографии для галереи на странице аренды. */
    @OneToMany(mappedBy = "car", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position ASC")
    @Builder.Default
    private List<CarPhoto> photos = new ArrayList<>();
}
