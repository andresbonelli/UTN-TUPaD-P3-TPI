package com.tup.programacion3.repository;

import com.tup.programacion3.model.entities.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductoRepository extends JpaRepository<Producto, Long> {
    Optional<Producto> findByNombreIgnoreCaseAndCategoriaIdAndEliminadoIsFalse(String nombre, Long categoriaId);

    boolean existsByCategoriaIdAndEliminadoIsFalse(Long categoriaId);
}
