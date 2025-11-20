package com.example.library.service;

import com.example.library.domain.Author;
import com.example.library.dto.AuthorDto;
import com.example.library.repository.AuthorRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AuthorService {

    private final AuthorRepository repository;

    public AuthorService(AuthorRepository repository) {
        this.repository = repository;
    }

    public AuthorDto create(AuthorDto dto) {
        Author author = new Author();
        author.setName(dto.getName());
        author.setBirthDate(dto.getBirthDate());
        author.setCountry(dto.getCountry());
        Author saved = repository.save(author);
        dto.setId(saved.getId());
        return dto;
    }

    public AuthorDto findById(Long id) {
        Author author = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author not found: " + id));
        AuthorDto dto = new AuthorDto();
        dto.setId(author.getId());
        dto.setName(author.getName());
        dto.setBirthDate(author.getBirthDate());
        dto.setCountry(author.getCountry());
        return dto;
    }

    public Page<AuthorDto> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(a -> {
            AuthorDto dto = new AuthorDto();
            dto.setId(a.getId());
            dto.setName(a.getName());
            dto.setBirthDate(a.getBirthDate());
            dto.setCountry(a.getCountry());
            return dto;
        });
    }

    public AuthorDto update(Long id, AuthorDto dto) {
        Author author = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Author not found: " + id));
        author.setName(dto.getName());
        author.setBirthDate(dto.getBirthDate());
        author.setCountry(dto.getCountry());
        return findById(id);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Author not found: " + id);
        }
        repository.deleteById(id);
    }
}
