package com.tup.programacion3.dto.pedido;

import com.tup.programacion3.controller.validation.OnCreate;
import com.tup.programacion3.controller.validation.OnUpdate;
import com.tup.programacion3.controller.validation.OnUpdateStatus;
import com.tup.programacion3.model.entities.Base;
import com.tup.programacion3.model.entities.DetallePedido;
import com.tup.programacion3.model.entities.Pedido;
import com.tup.programacion3.model.entities.Usuario;
import com.tup.programacion3.model.enums.Estado;
import com.tup.programacion3.model.enums.FormaPago;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Null;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public record PedidoRequestDTO(
        @Null(message = "No es posible modificar el estado del pedido desde este endpoint", groups = {OnCreate.class, OnUpdate.class})
        @NotNull(message = "El estado del pedido debe ser informado", groups = {OnUpdateStatus.class})
        Estado estado,

        @NotNull(message = "La forma de pago debe ser especificada", groups = {OnCreate.class, OnUpdate.class})
        @Null(message = "No es posible modificar la forma de pago desde este endpoint", groups = {OnUpdateStatus.class})
        FormaPago formaPago,

        @NotNull(message = "El teléfono de contacto debe ser informado", groups = {OnCreate.class})
        String telefono,

        @NotNull(message = "La dirección de entrega debe ser informada", groups = {OnCreate.class})
        String direccion,

        @NotNull(message = "Debe agregar al menos un detalle", groups = {OnCreate.class, OnUpdate.class})
        @Null(message = "No es posible modificar los detalles desde este endpoint", groups = {OnUpdateStatus.class})
        List<DetallePedidoRequestDTO> detalles
) {
    public Pedido toEntity(Usuario usuario, List<DetallePedido> detalles) {
        Pedido pedido = Pedido.builder()
                .formaPago(this.formaPago)
                .telefono(this.telefono)
                .direccion(this.direccion)
                .usuario(usuario)
                .estado(Estado.PENDIENTE)
                .fecha(LocalDate.now())
                .build();

        // Instanciamos los detalles usando el metodo ya integrado en la entidad
        if (null != detalles) {
            detalles.forEach(d ->
                    pedido.addDetallePedido(d.getCantidad(), d.getProducto())
            );
        }

        return pedido;
    }
    public void applyTo(Pedido pedido, Optional<List<DetallePedido>> detallePedidos) {
        if (null != this.estado) {
            pedido.setEstado(this.estado);
        }
        if (null != this.formaPago) {
            pedido.setFormaPago(this.formaPago);
        }
        
        detallePedidos.ifPresent(nuevoDetalle -> {
            pedido.getDetallePedidos().forEach(Base::borradoLogico);
            pedido.getDetallePedidos().clear();
            nuevoDetalle.forEach(d ->
                    pedido.addDetallePedido(d.getCantidad(), d.getProducto())
            );
        });
    }
}
