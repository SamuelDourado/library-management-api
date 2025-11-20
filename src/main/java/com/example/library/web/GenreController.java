package com.example.library.web;

import com.example.library.dto.GenreDto;
import com.example.library.service.GenreService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/genres")
public class GenreController {

    private final GenreService service;

    public GenreController(GenreService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GenreDto create(@Valid @RequestBody GenreDto dto) {
        return service.create(dto);
    }

    @GetMapping("/{id}")
    public GenreDto get(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping
    public List<GenreDto> list() {
        return service.findAll();
    }

    @PutMapping("/{id}")
    public GenreDto update(@PathVariable Long id, @Valid @RequestBody GenreDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
