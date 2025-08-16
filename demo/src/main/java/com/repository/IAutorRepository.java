package com.repository;

import com.model.DatosAutor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface IAutorRepository extends JpaRepository<DatosAutor, Long> {

    @Query("SELECT a FROM AutorEntity a WHERE :anio BETWEEN a.fechaNacimiento AND a.fechaFallecimiento")
    List<DatosAutor> findForYear(@Param("anio") int anio);
}
