package com.tup.programacion3.model.entities;

import com.tup.programacion3.model.enums.Estado;
import com.tup.programacion3.model.enums.FormaPago;
import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@ToString
@Entity
@Table(name = "pedido")
public class Pedido extends Base implements Calculable {

    @Builder.Default
    @Column(nullable = false)
    private LocalDate fecha = LocalDate.now();

    @Builder.Default
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Estado estado = Estado.PENDIENTE;

    @Builder.Default
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal total = BigDecimal.ZERO;

    @Column(name = "forma_pago")
    @Enumerated(EnumType.STRING)
    private FormaPago formaPago;

    @Builder.Default
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JoinColumn(name = "pedido_id")
    private Set<DetallePedido> detallePedidos = new HashSet<>();

    @ManyToOne
    @JoinColumn(name = "usuario_id")
    private Usuario usuario;

    @Column
    private String telefono;

    @Column
    private String direccion;

    @Override
    public void calcularTotal() {
        if (null == detallePedidos) {
            return;
        }
        total = detallePedidos.stream()
                .map(DetallePedido::getSubTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void addDetallePedido(int cantidad, Producto producto) {
        if (null == detallePedidos) {
            detallePedidos = new HashSet<>();
        }
        DetallePedido detalle = DetallePedido.builder()
                .cantidad(cantidad)
                .subTotal(producto.getPrecio().multiply(BigDecimal.valueOf(cantidad)))
                .producto(producto)
                .productoNombre(producto.getNombre())
                .precioUnitario(producto.getPrecio())
                .build();
        this.detallePedidos.add(detalle);
        calcularTotal();
    }

    public DetallePedido findDetallePedidoByProducto(Producto producto) {
        if (detallePedidos == null) return null;
        return detallePedidos.stream()
                .filter(d -> d.getProducto().equals(producto))
                .findFirst()
                .orElse(null);
    }

    public void deleteDetallePedidoByProducto(Producto producto) {
        if (detallePedidos == null) return;
        detallePedidos.removeIf(d -> d.getProducto().equals(producto));
        calcularTotal();
    }
}
