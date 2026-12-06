package com.example.coursework.service;

import com.example.coursework.dto.RentalSnapshot;
import com.example.coursework.model.Car;
import com.example.coursework.model.Rental;
import com.example.coursework.model.User;
import com.example.coursework.repository.CarRepository;
import com.example.coursework.repository.RentalRepository;
import com.example.coursework.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.xwpf.usermodel.ParagraphAlignment;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Экспорт отчётов в Excel (XLSX) и Word (DOCX) через Apache POI,
 * а также резервная копия аренд в двоичном формате (Java Serialization).
 *  - история аренд клиента (личный кабинет / «Мои аренды»);
 *  - все аренды (менеджер), в том числе файл .ser;
 *  - полный отчёт администратора: пользователи + автопарк + аренды.
 * Методы возвращают байты файла — контроллер отдаёт их как вложение.
 */
@Service
@RequiredArgsConstructor
public class ExportService {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final String[] RENTAL_HEADER_SELF = {"№", "Автомобиль", "Период", "Сумма, $", "Статус"};
    private static final String[] RENTAL_HEADER_FULL = {"№", "Клиент", "Телефон", "Автомобиль", "Период", "Сумма, $", "Статус"};
    private static final String[] USER_HEADER = {"id", "Логин", "Email", "Телефон", "Роль", "Подтверждён", "Регистрация"};
    private static final String[] CAR_HEADER = {"id", "Марка", "Модель", "Год", "Комплектация", "Госномер", "Цена, $", "Статус"};

    private final RentalRepository rentalRepository;
    private final UserRepository userRepository;
    private final CarRepository carRepository;

    /** Одна секция Word-документа: заголовок + шапка таблицы + строки. */
    private record Section(String heading, String[] header, List<String[]> rows) {}

    // ---------- Выборки данных ----------

    public List<Rental> rentalsOf(User client) {
        return rentalRepository.findByClientIdOrderByStartDateDesc(client.getId());
    }

    public List<Rental> allRentals() {
        return rentalRepository.findAllByOrderByStartDateDesc();
    }

    // ---------- Excel ----------

    /** История аренд: одна машина-отчёт; withClient — добавлять колонки клиента. */
    public byte[] rentalsExcel(List<Rental> rentals, boolean withClient) throws IOException {
        List<String[]> rows = new ArrayList<>();
        for (Rental rent : rentals) {
            rows.add(rentalRow(rent, withClient));
        }
        return excel("Аренды", withClient ? RENTAL_HEADER_FULL : RENTAL_HEADER_SELF, rows);
    }

    /** Резервная копия аренд в двоичном формате Java Serialization (файл .ser). */
    public byte[] rentalsBinary(List<Rental> rentals) throws IOException {
        List<RentalSnapshot> snapshots = new ArrayList<>();
        for (Rental rent : rentals) {
            snapshots.add(snapshot(rent));
        }
        return RentalSnapshot.toBytes(snapshots);
    }

    /** Полный отчёт администратора: три листа — пользователи, автопарк, аренды. */
    public byte[] fullReportExcel() throws IOException {
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            CellStyle header = headerStyle(wb);

            Sheet users = wb.createSheet("Пользователи");
            writeHeader(users, USER_HEADER, header);
            int row = 1;
            for (User u : userRepository.findAll()) {
                Row line = users.createRow(row++);
                line.createCell(0).setCellValue(u.getId());
                line.createCell(1).setCellValue(u.getUsername());
                line.createCell(2).setCellValue(nvl(u.getEmail()));
                line.createCell(3).setCellValue(nvl(u.getPhone()));
                line.createCell(4).setCellValue(u.getRole().name());
                line.createCell(5).setCellValue(Boolean.TRUE.equals(u.getEnabled()) ? "да" : "нет");
                line.createCell(6).setCellValue(u.getCreatedAt() != null ? u.getCreatedAt().format(DATE) : "—");
            }

            Sheet cars = wb.createSheet("Автомобили");
            writeHeader(cars, CAR_HEADER, header);
            row = 1;
            for (Car car : carRepository.findAll()) {
                Row line = cars.createRow(row++);
                line.createCell(0).setCellValue(car.getId());
                line.createCell(1).setCellValue(car.getBrand());
                line.createCell(2).setCellValue(car.getModel());
                line.createCell(3).setCellValue(car.getReleaseYear() != null ? car.getReleaseYear() : 0);
                line.createCell(4).setCellValue(nvl(car.getTrimLevel()));
                line.createCell(5).setCellValue(car.getLicensePlate());
                line.createCell(6).setCellValue(car.getPricePerDay().doubleValue());
                line.createCell(7).setCellValue(car.getStatus().name());
            }

            Sheet rentals = wb.createSheet("Аренды");
            writeHeader(rentals, RENTAL_HEADER_FULL, header);
            row = 1;
            for (Rental rent : allRentals()) {
                Row line = rentals.createRow(row++);
                line.createCell(0).setCellValue(rent.getId());
                line.createCell(1).setCellValue(rent.getClient().getUsername());
                line.createCell(2).setCellValue(nvl(rent.getClient().getPhone()));
                line.createCell(3).setCellValue(carTitle(rent.getCar()));
                line.createCell(4).setCellValue(rent.getStartDate().format(DATE) + " — " + rent.getEndDate().format(DATE));
                line.createCell(5).setCellValue(rent.getTotalPrice().doubleValue());
                line.createCell(6).setCellValue(rent.getStatus().name());
            }

            wb.write(out);
            return out.toByteArray();
        }
    }

    /** Лист Excel: шапка + строки. */
    private byte[] excel(String sheetName, String[] header, List<String[]> rows) throws IOException {
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet(sheetName);
            writeHeader(sheet, header, headerStyle(wb));
            int row = 1;
            for (String[] values : rows) {
                Row line = sheet.createRow(row++);
                for (int col = 0; col < values.length; col++) {
                    line.createCell(col).setCellValue(values[col]);
                }
            }
            for (int col = 0; col < header.length; col++) {
                sheet.setColumnWidth(col, col == 3 ? 7000 : 4200);
            }
            wb.write(out);
            return out.toByteArray();
        }
    }

    // ---------- Word ----------

    public byte[] rentalsWord(List<Rental> rentals, String title, boolean withClient) throws IOException {
        List<String[]> rows = new ArrayList<>();
        for (Rental rent : rentals) {
            rows.add(rentalRow(rent, withClient));
        }
        return wordReport(title, List.of(new Section("Аренды", withClient ? RENTAL_HEADER_FULL : RENTAL_HEADER_SELF, rows)));
    }

    /** Полный Word-отчёт администратора: три раздела с таблицами. */
    public byte[] fullReportWord() throws IOException {
        List<String[]> userRows = new ArrayList<>();
        for (User u : userRepository.findAll()) {
            userRows.add(new String[]{
                    String.valueOf(u.getId()),
                    u.getUsername(),
                    nvl(u.getEmail()),
                    nvl(u.getPhone()),
                    u.getRole().name(),
                    Boolean.TRUE.equals(u.getEnabled()) ? "да" : "нет",
                    u.getCreatedAt() != null ? u.getCreatedAt().format(DATE) : "—"
            });
        }
        List<String[]> carRows = new ArrayList<>();
        for (Car car : carRepository.findAll()) {
            carRows.add(new String[]{
                    String.valueOf(car.getId()),
                    car.getBrand(),
                    car.getModel(),
                    car.getReleaseYear() != null ? String.valueOf(car.getReleaseYear()) : "—",
                    nvl(car.getTrimLevel()),
                    car.getLicensePlate(),
                    car.getPricePerDay().toPlainString(),
                    car.getStatus().name()
            });
        }
        List<String[]> rentalRows = new ArrayList<>();
        for (Rental rent : allRentals()) {
            rentalRows.add(rentalRow(rent, true));
        }
        return wordReport("Полный отчёт CarRent",
                List.of(new Section("Пользователи", USER_HEADER, userRows),
                        new Section("Автомобили", CAR_HEADER, carRows),
                        new Section("Аренды", RENTAL_HEADER_FULL, rentalRows)));
    }

    /** Word-документ: центральный заголовок и таблица на каждую секцию. */
    private byte[] wordReport(String title, List<Section> sections) throws IOException {
        try (XWPFDocument doc = new XWPFDocument(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            XWPFParagraph titleParagraph = doc.createParagraph();
            titleParagraph.setAlignment(ParagraphAlignment.CENTER);
            XWPFRun titleRun = titleParagraph.createRun();
            titleRun.setText(title);
            titleRun.setBold(true);
            titleRun.setFontSize(16);

            for (Section section : sections) {
                XWPFParagraph heading = doc.createParagraph();
                heading.setSpacingBefore(200);
                XWPFRun headingRun = heading.createRun();
                headingRun.setText(section.heading());
                headingRun.setBold(true);
                headingRun.setFontSize(13);

                XWPFTable table = doc.createTable(section.rows().size() + 1, section.header().length);
                for (int col = 0; col < section.header().length; col++) {
                    table.getRow(0).getCell(col).setText(section.header()[col]);
                }
                for (int r = 0; r < section.rows().size(); r++) {
                    String[] values = section.rows().get(r);
                    for (int col = 0; col < values.length; col++) {
                        table.getRow(r + 1).getCell(col).setText(values[col]);
                    }
                }
            }
            doc.write(out);
            return out.toByteArray();
        }
    }

    // ---------- Вспомогательные ----------

    private String[] rentalRow(Rental rent, boolean withClient) {
        List<String> values = new ArrayList<>();
        values.add(String.valueOf(rent.getId()));
        if (withClient) {
            values.add(rent.getClient().getUsername());
            values.add(nvl(rent.getClient().getPhone()));
        }
        values.add(carTitle(rent.getCar()));
        values.add(rent.getStartDate().format(DATE) + " — " + rent.getEndDate().format(DATE));
        values.add(rent.getTotalPrice().toPlainString());
        values.add(rent.getStatus().name());
        return values.toArray(new String[0]);
    }

    /** Снимок аренды для двоичной сериализации: данные без форматирования. */
    private RentalSnapshot snapshot(Rental rent) {
        Car car = rent.getCar();
        return RentalSnapshot.builder()
                .id(rent.getId())
                .client(rent.getClient().getUsername())
                .brand(car.getBrand())
                .model(car.getModel())
                .licensePlate(car.getLicensePlate())
                .startDate(rent.getStartDate())
                .endDate(rent.getEndDate())
                .totalPrice(rent.getTotalPrice())
                .status(rent.getStatus())
                .build();
    }

    private String carTitle(Car car) {
        return car.getBrand() + " " + car.getModel() + " (" + car.getLicensePlate() + ")";
    }

    private String nvl(String value) {
        return value == null || value.isBlank() ? "—" : value;
    }

    private CellStyle headerStyle(Workbook wb) {
        CellStyle style = wb.createCellStyle();
        Font font = wb.createFont();
        font.setBold(true);
        style.setFont(font);
        return style;
    }

    private void writeHeader(Sheet sheet, String[] header, CellStyle style) {
        Row line = sheet.createRow(0);
        for (int col = 0; col < header.length; col++) {
            Cell cell = line.createCell(col);
            cell.setCellValue(header[col]);
            cell.setCellStyle(style);
        }
    }
}
