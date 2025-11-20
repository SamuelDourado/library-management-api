package com.example.library.repository;

import com.example.library.domain.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<Book, Long> {

    boolean existsByIsbn(String isbn);

    @Query("""
        SELECT b FROM Book b
        LEFT JOIN b.genres g
        WHERE (:authorId IS NULL OR b.author.id = :authorId)
          AND (:genreId IS NULL OR g.id = :genreId)
          AND (:title IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :title, '%')))
    """)
    Page<Book> search(
            @Param("authorId") Long authorId,
            @Param("genreId") Long genreId,
            @Param("title") String title,
            Pageable pageable
    );
}
