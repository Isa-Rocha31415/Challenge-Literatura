package com.model;

import java.util.List;
import jakarta.persistence.*;

@Entity
@Table(name = "libros")
public class Libro {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long Id;

    @Column(unique = true)
    private String titulo;
    @ElementCollection
    @CollectionTable(name = "libro_autores", joinColumns = @JoinColumn(name = "libro_id"))
    private List<String> autor;

    @ElementCollection
    @CollectionTable(name = "libro_idiomas", joinColumns = @JoinColumn(name = "libro_id"))
    private List<String> idiomas;
    private Double descargas;

    public Libro() {
    }

    public Libro(DatosLibros datoslibros) {
        this.titulo = datoslibros.titulo();
        this.autor = datoslibros.autor().stream()
                         .map(a -> a.nombre())
                         .toList();
        this.idiomas = datoslibros.idiomas();
        this.descargas = datoslibros.numeroDeDescargas();
    }

    // Getters y Setters (igual que los tuyos, correctos)
    public Long getId() {
        return Id;
    }

    public void setId(Long id) {
        Id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }


    public List<String> getAutor() {
        return autor;
    }

    public void setAutor(List<String> autor) {
        this.autor = autor;
    }

    public List<String> getIdiomas() {
        return idiomas;
    }

    public void setIdiomas(List<String> idiomas) {
        this.idiomas = idiomas;
    }
    public Double getDescargas() { return descargas; }
    public void setDescargas(Double descargas) { this.descargas = descargas; }

    @Override
    public String toString() {
        return "Libro{" +
                "Id=" + Id +
                ", titulo='" + titulo + '\'' +
                ", autor=" + autor + 
                ", idiomas=" + idiomas +
                ", descargas=" + descargas +
                '}';
    }
}