package com.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

import java.util.List;
import java.util.OptionalDouble;
@JsonIgnoreProperties(ignoreUnknown = true)
public record DatosLibros(    
    @JsonAlias("title")String titulo,
    @JsonAlias("authors")List<DatosAutor> autor,
    @JsonAlias("languages")List<String> idiomas,
    @JsonAlias("download_count")Double numeroDeDescargas)
    {
}
