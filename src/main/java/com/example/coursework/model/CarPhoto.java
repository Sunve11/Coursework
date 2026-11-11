package com.example.coursework.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Дополнительная фотография автомобиля для галереи на странице аренды
 * (салон, экстерьер и т.п.). Главное фото хранится в Car.photoUrl.
 */
@Entity
@Table(name = "car_photos")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CarPhoto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "car_id", nullable = false)
    private Car car;

    /** Путь к фотографии, например /img/cars/interior-1.svg. */
    @Column(nullable = false, length = 255)
    private String url;

    /** Порядок показа в галерее (0 — сразу после главного фото). */
    @Column(nullable = false)
    private int position;
}
