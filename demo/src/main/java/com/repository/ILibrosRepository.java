package com.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import com.model.Libro;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public interface ILibrosRepository extends JpaRepository<Libro, Long> {
    @EntityGraph(attributePaths = {"autor", "idiomas"})
    Optional<Libro> findByTituloContainingIgnoreCase(String titulo);
    
    @EntityGraph(attributePaths = {"autor", "idiomas"})
    List<Libro> findByIdiomasContaining(String idioma);
}
