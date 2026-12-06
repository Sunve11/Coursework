package com.example.coursework.dto;

import com.example.coursework.model.RentalStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Снимок аренды для двоичной сериализации (Java Serialization):
 * резервная копия аренд в файле .ser (GET /export/rentals.ser).
 * Сериализуются не сущности Hibernate (у них ленивые прокси), а простые
 * снимки из примитивных полей, поэтому формат файла стабилен.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RentalSnapshot implements Serializable {

    /**
     * Версия класса в потоке сериализации. Если после изменения полей класса
     * прочитать старый файл с другой версией — InvalidClassException.
     */
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String client;
    private String brand;
    private String model;
    private String licensePlate;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal totalPrice;
    private RentalStatus status;

    /** Сериализация: запись списка снимков в двоичный поток (ObjectOutputStream). */
    public static byte[] toBytes(List<RentalSnapshot> snapshots) throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(snapshots);
        }
        return bytes.toByteArray();
    }

    /**
     * Десериализация: обратное чтение (ObjectInputStream). Предназначена только
     * для данных, созданных самим приложением: читать чужие файлы через
     * ObjectInputStream опасно (исполнение произвольного кода), поэтому
     * загрузка файлов через веб-интерфейс не предусмотрена.
     */
    @SuppressWarnings("unchecked")
    public static List<RentalSnapshot> fromBytes(byte[] content) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(content))) {
            return (List<RentalSnapshot>) in.readObject();
        }
    }
}
