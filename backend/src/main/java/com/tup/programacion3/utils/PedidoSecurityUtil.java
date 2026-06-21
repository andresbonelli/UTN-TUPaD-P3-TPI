package com.tup.programacion3.utils;

import com.tup.programacion3.repository.PedidoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("pedidoSecurity")
@RequiredArgsConstructor
public class PedidoSecurityUtil {

    private final PedidoRepository pedidoRepository;

    /**
     * Logica para verificar si un pedido pertenece a un usuario antes de permitirle acceso.
     * Se obtiene el id del usuario autenticado y se compara con el id del usuario dueño del pedido.
     */
    public boolean esPropietario(Long pedidoId, Authentication authentication) {
        return pedidoRepository.findById(pedidoId)
                .map(pedido -> {
                    long usuarioId = Long.parseLong((String) authentication.getPrincipal());
                    return pedido.getUsuario().getId().equals(usuarioId);
                })
                .orElse(false);
    }
}
