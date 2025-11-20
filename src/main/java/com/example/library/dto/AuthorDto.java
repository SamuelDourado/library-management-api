package com.example.library.dto;

import java.time.LocalDate;

public class AuthorDto {

    private Long id;
    private String name;
    private LocalDate birthDate;
    private String country;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }
}
