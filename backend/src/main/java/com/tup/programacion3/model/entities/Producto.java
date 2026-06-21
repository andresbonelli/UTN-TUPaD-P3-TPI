package com.tup.programacion3.model.entities;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;


@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@ToString
@EqualsAndHashCode(callSuper = false, onlyExplicitlyIncluded = true)
@Entity
@Table(name = "producto")
public class Producto extends Base {

    @EqualsAndHashCode.Include
    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false)
    private BigDecimal precio;

    @Column(length = 1000)
    private String descripcion;

    @Column(nullable = false)
    private int stock;

    @Column(length = 1000)
    private String imagen;

    @Column(nullable = false)
    private boolean disponible;

    @EqualsAndHashCode.Include
    @ManyToOne
    @JoinColumn(name = "categoria_id", nullable = false)
    private Categoria categoria;
}
