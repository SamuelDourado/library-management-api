package com.example.library.web;

import com.example.library.dto.BookReportItemDto;
import com.example.library.service.ReportService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/books")
    public Page<BookReportItemDto> getBooksReport(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long authorId,
            @RequestParam(required = false) Long genreId,
            @RequestParam(required = false) Integer yearFrom,
            @RequestParam(required = false) Integer yearTo
    ) {
        return reportService.getBooksReport(authorId, genreId, yearFrom, yearTo, PageRequest.of(page, size));
    }

    @GetMapping("/books/pdf")
    public ResponseEntity<byte[]> getBooksReportPdf(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Long authorId,
            @RequestParam(required = false) Long genreId,
            @RequestParam(required = false) Integer yearFrom,
            @RequestParam(required = false) Integer yearTo
    ) {
        Page<BookReportItemDto> reportPage = reportService.getBooksReport(authorId, genreId, yearFrom, yearTo, PageRequest.of(page, size));
        byte[] pdf = reportService.generateBooksReportPdf(reportPage, authorId, genreId, yearFrom, yearTo);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=books-report.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
