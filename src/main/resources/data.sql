INSERT INTO authors (id, name, birth_date, country) VALUES (1, 'Robert C. Martin', '1952-12-05', 'USA');
INSERT INTO authors (id, name, birth_date, country) VALUES (2, 'Joshua Bloch', '1961-08-28', 'USA');

INSERT INTO genres (id, name) VALUES (1, 'Programming');
INSERT INTO genres (id, name) VALUES (2, 'Software Engineering');

INSERT INTO books (id, title, isbn, publication_year, pages, author_id, cover_url)
VALUES (1, 'Clean Code', '9780132350884', 2008, 464, 1, null);

INSERT INTO books (id, title, isbn, publication_year, pages, author_id, cover_url)
VALUES (2, 'Effective Java', '9780134685991', 2018, 416, 2, null);

INSERT INTO book_genres (book_id, genre_id) VALUES (1, 1);
INSERT INTO book_genres (book_id, genre_id) VALUES (1, 2);
INSERT INTO book_genres (book_id, genre_id) VALUES (2, 1);
