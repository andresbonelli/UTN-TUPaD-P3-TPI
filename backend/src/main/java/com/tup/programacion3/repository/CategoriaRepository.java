package com.tup.programacion3.repository;

import com.tup.programacion3.model.entities.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    @Query("SELECT c FROM Categoria c WHERE c.eliminado IS FALSE AND UPPER(TRIM(c.nombre)) = UPPER(TRIM(:nombre))")
    Optional<Categoria> findByNombreIgnoreCase(String nombre);
}
