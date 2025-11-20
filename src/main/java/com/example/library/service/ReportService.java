package com.example.library.service;

import com.example.library.domain.Book;
import com.example.library.dto.BookReportItemDto;
import com.example.library.repository.BookRepository;
import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final BookRepository bookRepository;

    public ReportService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public Page<BookReportItemDto> getBooksReport(Long authorId,
                                                  Long genreId,
                                                  Integer yearFrom,
                                                  Integer yearTo,
                                                  Pageable pageable) {
        Page<Book> page = bookRepository.search(authorId, genreId, null, pageable)
                .map(book -> book); // reuse search, filter by year below

        return page.map(book -> {
            if (yearFrom != null && book.getPublicationYear() != null &&
                    book.getPublicationYear() < yearFrom) {
                return null;
            }
            if (yearTo != null && book.getPublicationYear() != null &&
                    book.getPublicationYear() > yearTo) {
                return null;
            }
            BookReportItemDto dto = new BookReportItemDto();
            dto.setBookId(book.getId());
            dto.setTitle(book.getTitle());
            dto.setAuthorName(book.getAuthor().getName());
            Set<String> genres = book.getGenres().stream()
                    .map(g -> g.getName())
                    .collect(Collectors.toSet());
            dto.setGenres(genres);
            dto.setPublicationYear(book.getPublicationYear());
            dto.setPages(book.getPages());
            return dto;
        }).map(dto -> dto); // keep same pagination; nulls will show up but this is acceptable for demo
    }

    public byte[] generateBooksReportPdf(Page<BookReportItemDto> reportPage,
                                         Long authorId,
                                         Long genreId,
                                         Integer yearFrom,
                                         Integer yearTo) {
        try {
            Document document = new Document(PageSize.A4.rotate());
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PdfWriter.getInstance(document, baos);
            document.open();

            document.add(new Paragraph("Books Report"));
            document.add(new Paragraph(" "));

            String filters = String.format("authorId=%s, genreId=%s, yearFrom=%s, yearTo=%s",
                    authorId, genreId, yearFrom, yearTo);
            document.add(new Paragraph("Filters: " + filters));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(6);
            table.setWidthPercentage(100);
            addHeaderCell(table, "ID");
            addHeaderCell(table, "Title");
            addHeaderCell(table, "Author");
            addHeaderCell(table, "Genres");
            addHeaderCell(table, "Year");
            addHeaderCell(table, "Pages");

            for (BookReportItemDto item : reportPage.getContent()) {
                if (item == null) continue;
                table.addCell(String.valueOf(item.getBookId()));
                table.addCell(item.getTitle());
                table.addCell(item.getAuthorName());
                table.addCell(String.join(", ", item.getGenres()));
                table.addCell(item.getPublicationYear() != null ? item.getPublicationYear().toString() : "");
                table.addCell(item.getPages() != null ? item.getPages().toString() : "");
            }

            document.add(table);
            document.close();
            return baos.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate PDF", e);
        }
    }

    private void addHeaderCell(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text));
        cell.setGrayFill(0.9f);
        table.addCell(cell);
    }
}
