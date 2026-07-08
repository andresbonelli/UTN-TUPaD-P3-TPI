package com.tup.programacion3.repository;

import com.tup.programacion3.model.entities.Pedido;
import com.tup.programacion3.model.enums.Estado;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    /**
     * Obtener todos los pedidos con sus detalles.
     */
    @Query("SELECT p FROM Pedido p LEFT JOIN FETCH p.detallePedidos WHERE p.eliminado IS FALSE")
    List<Pedido> findAllWithDetails();

    List<Pedido> findByUsuarioIdAndEliminadoIsFalse(Long id);

    /**
     * Verifica si existe al menos un pedido que contiene un producto específico
     * y cuyo estado no está en la lista de estados inactivos proporcionada.
     * @param productoId El ID del producto a buscar.
     * @param estados La lista de estados a excluir (ej. TERMINADO, CANCELADO).
     * @return true si existe al menos un pedido activo con ese producto.
     */
    boolean existsByDetallePedidos_Producto_IdAndEstadoNotIn(Long productoId, List<Estado> estados);
}
