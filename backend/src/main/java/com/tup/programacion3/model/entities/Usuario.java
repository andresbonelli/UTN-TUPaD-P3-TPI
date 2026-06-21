package com.tup.programacion3.model.entities;

import com.tup.programacion3.model.enums.Rol;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.util.HashSet;
import java.util.Set;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@ToString(exclude = {"pedidos", "hashClave"})
@EqualsAndHashCode(callSuper = true, exclude = {"pedidos", "hashClave"})
@Entity
@Table(name = "usuario")
public class Usuario extends Base {

    @Column(length = 50)
    private String nombre;

    @Column(length = 50)
    private String apellido;

    @Column(nullable = false, unique = true, length = 50)
    private String mail;

    @Column(length = 10)
    private String celular;

    @Column(name = "clave", nullable = false)
    private String hashClave;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Rol rol;

    @Builder.Default
    @OneToMany(mappedBy = "usuario", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Pedido> pedidos = new HashSet<>();
}
