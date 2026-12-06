package com.example.coursework.controller;

import com.example.coursework.model.User;
import com.example.coursework.service.ExportService;
import com.example.coursework.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

import java.io.IOException;

/**
 * Выгрузка отчётов в Excel (XLSX) и Word (DOCX):
 *  - /export/my-rentals.* — история аренд текущего клиента;
 *  - /export/rentals.*    — все аренды (менеджер, админ);
 *  - /export/rentals.ser  — резервная копия аренд в двоичном формате (Java Serialization);
 *  - /export/full-report.* — полный отчёт: пользователи, автопарк, аренды (админ).
 * Доступ разграничен в SecurityConfig.
 */
@Controller
@RequiredArgsConstructor
public class ExportController {

    private static final String XLSX = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
    private static final String DOCX = "application/vnd.openxmlformats-officedocument.wordprocessingml.document";

    private final ExportService exportService;
    private final UserService userService;

    @GetMapping("/export/my-rentals.xlsx")
    public ResponseEntity<byte[]> myRentalsExcel(Authentication authentication) throws IOException {
        User client = userService.getByUsername(authentication.getName());
        return file(exportService.rentalsExcel(exportService.rentalsOf(client), false), "my-rentals.xlsx");
    }

    @GetMapping("/export/my-rentals.docx")
    public ResponseEntity<byte[]> myRentalsWord(Authentication authentication) throws IOException {
        User client = userService.getByUsername(authentication.getName());
        return file(exportService.rentalsWord(exportService.rentalsOf(client),
                "История аренд — " + client.getUsername(), false), "my-rentals.docx");
    }

    @GetMapping("/export/rentals.xlsx")
    public ResponseEntity<byte[]> allRentalsExcel() throws IOException {
        return file(exportService.rentalsExcel(exportService.allRentals(), true), "all-rentals.xlsx");
    }

    @GetMapping("/export/rentals.docx")
    public ResponseEntity<byte[]> allRentalsWord() throws IOException {
        return file(exportService.rentalsWord(exportService.allRentals(), "Все аренды CarRent", true),
                "all-rentals.docx");
    }

    /** Резервная копия всех аренд в двоичном формате Java Serialization. */
    @GetMapping("/export/rentals.ser")
    public ResponseEntity<byte[]> allRentalsBinary() throws IOException {
        return file(exportService.rentalsBinary(exportService.allRentals()), "rentals.ser");
    }

    @GetMapping("/export/full-report.xlsx")
    public ResponseEntity<byte[]> fullReportExcel() throws IOException {
        return file(exportService.fullReportExcel(), "full-report.xlsx");
    }

    @GetMapping("/export/full-report.docx")
    public ResponseEntity<byte[]> fullReportWord() throws IOException {
        return file(exportService.fullReportWord(), "full-report.docx");
    }

    /** Файл как вложение для скачивания (Content-Disposition: attachment). */
    private ResponseEntity<byte[]> file(byte[] content, String filename) {
        // .ser — двоичная сериализация Java: тип «произвольный поток байтов»
        MediaType type = filename.endsWith(".docx") ? MediaType.parseMediaType(DOCX)
                : filename.endsWith(".ser") ? MediaType.APPLICATION_OCTET_STREAM
                : MediaType.parseMediaType(XLSX);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(type)
                .body(content);
    }
}
