# Library Management API - Technical Assessment

This project is a reference implementation of the **Library Management API**. It uses Spring Boot, Spring Data JPA, H2 in-memory database, a local file storage service that mimics AWS S3 uploads, and a simple PDF generation flow for the books report.

## How to run

```bash
mvn spring-boot:run
```

Then access for example:

- `GET http://localhost:8080/api/authors`
- `GET http://localhost:8080/api/books`
- `GET http://localhost:8080/api/reports/books`
- `GET http://localhost:8080/api/reports/books/pdf`

The application loads some sample data from `data.sql`.

## Main Features

- CRUD for Authors, Books, and Genres
- 1:N relationship (Author → Book) and N:M relationship (Book ↔ Genre)
- File upload endpoint that stores files locally but is structured as an abstraction that could be replaced with real S3
- Reports endpoint that returns:
  - Paginated JSON report of books
  - The same report as a PDF file
- Basic unit tests for `BookService` and `BookController`
