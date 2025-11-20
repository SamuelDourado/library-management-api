package com.example.library.service;

import com.example.library.domain.Author;
import com.example.library.domain.Book;
import com.example.library.domain.Genre;
import com.example.library.dto.BookDto;
import com.example.library.repository.AuthorRepository;
import com.example.library.repository.BookRepository;
import com.example.library.repository.GenreRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

public class BookServiceTest {

    @Test
    void createShouldPersistBook() {
        BookRepository bookRepository = Mockito.mock(BookRepository.class);
        AuthorRepository authorRepository = Mockito.mock(AuthorRepository.class);
        GenreRepository genreRepository = Mockito.mock(GenreRepository.class);

        when(bookRepository.existsByIsbn("123")).thenReturn(false);
        Author author = new Author();
        author.setId(1L);
        author.setName("Author");
        when(authorRepository.findById(1L)).thenReturn(Optional.of(author));

        Genre genre = new Genre();
        genre.setId(10L);
        genre.setName("Programming");
        when(genreRepository.findById(10L)).thenReturn(Optional.of(genre));

        Book saved = new Book();
        saved.setId(100L);
        saved.setTitle("Test");
        saved.setIsbn("123");
        saved.setAuthor(author);
        saved.setGenres(Set.of(genre));
        when(bookRepository.save(ArgumentMatchers.any(Book.class))).thenReturn(saved);

        BookService service = new BookService(bookRepository, authorRepository, genreRepository);

        BookDto dto = new BookDto();
        dto.setTitle("Test");
        dto.setIsbn("123");
        dto.setAuthorId(1L);
        dto.setGenreIds(Set.of(10L));

        BookDto result = service.create(dto);

        assertNotNull(result.getId());
        assertEquals("Test", result.getTitle());
        assertEquals("123", result.getIsbn());
        assertEquals(1L, result.getAuthorId());
        assertTrue(result.getGenreIds().contains(10L));
    }

    @Test
    void createShouldThrowOnDuplicateIsbn() {
        BookRepository bookRepository = Mockito.mock(BookRepository.class);
        AuthorRepository authorRepository = Mockito.mock(AuthorRepository.class);
        GenreRepository genreRepository = Mockito.mock(GenreRepository.class);

        when(bookRepository.existsByIsbn("123")).thenReturn(true);

        BookService service = new BookService(bookRepository, authorRepository, genreRepository);
        BookDto dto = new BookDto();
        dto.setIsbn("123");

        assertThrows(DataIntegrityViolationException.class, () -> service.create(dto));
    }
}
