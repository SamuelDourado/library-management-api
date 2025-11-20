package com.example.library.service;

import com.example.library.domain.Genre;
import com.example.library.dto.GenreDto;
import com.example.library.repository.GenreRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class GenreService {

    private final GenreRepository repository;

    public GenreService(GenreRepository repository) {
        this.repository = repository;
    }

    public GenreDto create(GenreDto dto) {
        Genre genre = new Genre();
        genre.setName(dto.getName());
        Genre saved = repository.save(genre);
        dto.setId(saved.getId());
        return dto;
    }

    public GenreDto findById(Long id) {
        Genre genre = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Genre not found: " + id));
        GenreDto dto = new GenreDto();
        dto.setId(genre.getId());
        dto.setName(genre.getName());
        return dto;
    }

    public List<GenreDto> findAll() {
        return repository.findAll().stream().map(g -> {
            GenreDto dto = new GenreDto();
            dto.setId(g.getId());
            dto.setName(g.getName());
            return dto;
        }).collect(Collectors.toList());
    }

    public GenreDto update(Long id, GenreDto dto) {
        Genre genre = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Genre not found: " + id));
        genre.setName(dto.getName());
        return findById(id);
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Genre not found: " + id);
        }
        repository.deleteById(id);
    }
}
