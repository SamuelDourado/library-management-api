package com.example.library.service;

import com.example.library.domain.Author;
import com.example.library.domain.Book;
import com.example.library.domain.Genre;
import com.example.library.dto.BookDto;
import com.example.library.repository.AuthorRepository;
import com.example.library.repository.BookRepository;
import com.example.library.repository.GenreRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Transactional
public class BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final GenreRepository genreRepository;

    public BookService(BookRepository bookRepository,
                       AuthorRepository authorRepository,
                       GenreRepository genreRepository) {
        this.bookRepository = bookRepository;
        this.authorRepository = authorRepository;
        this.genreRepository = genreRepository;
    }

    public BookDto create(BookDto dto) {
        if (bookRepository.existsByIsbn(dto.getIsbn())) {
            throw new DataIntegrityViolationException("Book with ISBN already exists: " + dto.getIsbn());
        }
        Book book = toEntity(dto);
        Book saved = bookRepository.save(book);
        return toDto(saved);
    }

    public BookDto findById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + id));
        return toDto(book);
    }

    public Page<BookDto> findAll(Long authorId, Long genreId, String title, Pageable pageable) {
        Page<Book> page = bookRepository.search(authorId, genreId, title, pageable);
        return page.map(this::toDto);
    }

    public BookDto update(Long id, BookDto dto) {
        Book existing = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found: " + id));
        existing.setTitle(dto.getTitle());
        existing.setIsbn(dto.getIsbn());
        existing.setPublicationYear(dto.getPublicationYear());
        existing.setPages(dto.getPages());

        Author author = authorRepository.findById(dto.getAuthorId())
                .orElseThrow(() -> new ResourceNotFoundException("Author not found: " + dto.getAuthorId()));
        existing.setAuthor(author);

        Set<Genre> genres = loadGenres(dto.getGenreIds());
        existing.setGenres(genres);

        return toDto(existing);
    }

    public void delete(Long id) {
        if (!bookRepository.existsById(id)) {
            throw new ResourceNotFoundException("Book not found: " + id);
        }
        bookRepository.deleteById(id);
    }

    private Book toEntity(BookDto dto) {
        Book book = new Book();
        book.setTitle(dto.getTitle());
        book.setIsbn(dto.getIsbn());
        book.setPublicationYear(dto.getPublicationYear());
        book.setPages(dto.getPages());

        Author author = authorRepository.findById(dto.getAuthorId())
                .orElseThrow(() -> new ResourceNotFoundException("Author not found: " + dto.getAuthorId()));
        book.setAuthor(author);

        Set<Genre> genres = loadGenres(dto.getGenreIds());
        book.setGenres(genres);
        book.setCoverUrl(dto.getCoverUrl());
        return book;
    }

    private Set<Genre> loadGenres(Set<Long> genreIds) {
        if (genreIds == null || genreIds.isEmpty()) {
            return new HashSet<>();
        }
        return genreIds.stream()
                .map(id -> genreRepository.findById(id)
                        .orElseThrow(() -> new ResourceNotFoundException("Genre not found: " + id)))
                .collect(Collectors.toSet());
    }

    private BookDto toDto(Book book) {
        BookDto dto = new BookDto();
        dto.setId(book.getId());
        dto.setTitle(book.getTitle());
        dto.setIsbn(book.getIsbn());
        dto.setPublicationYear(book.getPublicationYear());
        dto.setPages(book.getPages());
        dto.setAuthorId(book.getAuthor().getId());
        dto.setAuthorName(book.getAuthor().getName());
        dto.setGenreIds(book.getGenres().stream().map(Genre::getId).collect(Collectors.toSet()));
        dto.setGenreNames(book.getGenres().stream().map(Genre::getName).collect(Collectors.toSet()));
        dto.setCoverUrl(book.getCoverUrl());
        return dto;
    }
}
