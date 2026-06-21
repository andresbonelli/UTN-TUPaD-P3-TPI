import type { Order } from "../../../types";
import { getOrders, updateOrderStatus } from "../../../api";

let orders: Order[] = [];
let mensajeError = "";
let editingOrder: Order | null = null;

try {
  orders = await getOrders();
} catch (error) {
  if (error instanceof Error) mensajeError = error.message;
}

// Badge de estado
const estadoBadge = (estado: string) => {
  const map: Record<string, string> = {
    PENDIENTE:  "order-badge--yellow",
    CONFIRMADO: "order-badge--blue",
    TERMINADO:  "order-badge--green",
    CANCELADO:  "order-badge--red",
  };
  const label: Record<string, string> = {
    PENDIENTE: "Pendiente", CONFIRMADO: "Confirmado",
    TERMINADO: "Terminado", CANCELADO:  "Cancelado",
  };
  return `<span class="order-badge ${map[estado] ?? ''}">${label[estado] ?? estado}</span>`;
};

// Renderizar cards de pedidos
const renderizarPedidos = (pedidos: Order[], error: string) => {
  const container = document.getElementById("orders-container") as HTMLDivElement;
  container.innerHTML = "";

  if (error) {
    container.innerHTML = `<div class="empty-state"><h3 class="empty-state-title">❌ ${error}</h3></div>`;
    return;
  }
  if (pedidos.length === 0) {
    container.innerHTML = `
      <div class="empty-state">
        <h3 class="empty-state-title">No hay pedidos</h3>
        <p class="empty-state-subtitle">No se encontraron pedidos con ese filtro</p>
      </div>`;
    return;
  }

  pedidos.forEach((o) => {
    const cliente = o.usuario ? `${o.usuario.nombre ?? ""} ${o.usuario.apellido ?? ""}`.trim() || o.usuario.mail : "–";
    const fecha   = new Date(o.fecha).toLocaleString("es-AR", { dateStyle: "medium", timeStyle: "short" });
    const card    = document.createElement("div");
    card.classList.add("order-card");
    card.innerHTML = `
      <div class="order-card-main">
        <div class="order-card-info">
          <span class="order-card-id">Pedido #${o.id}</span>
          <span class="order-card-meta">Cliente: ${cliente}</span>
          <span class="order-card-meta">${fecha}</span>
        </div>
        ${estadoBadge(o.estado)}
      </div>
      <div class="order-card-footer">
        <span class="order-card-products">${o.detalles.length} producto(s)</span>
        <span class="order-card-total">$${o.total.toLocaleString()}</span>
      </div>
    `;
    card.addEventListener("click", () => abrirModal(o));
    container.appendChild(card);
  });
};

// Filtro
document.getElementById("filtro-estado")?.addEventListener("change", (e) => {
  const estado = (e.target as HTMLSelectElement).value;
  const filtrados = estado ? orders.filter(o => o.estado === estado) : orders;
  renderizarPedidos(filtrados, "");
});

// Modal vista detalles / editar estado
const modal          = document.getElementById("modal-pedido") as HTMLDivElement;
const btnClose       = document.getElementById("btn-close-modal-pedido") as HTMLButtonElement;
const btnGuardar     = document.getElementById("btn-guardar-pedido") as HTMLButtonElement;
const selectEstado   = document.getElementById("pedido-estado") as HTMLSelectElement;
const mensajePedido  = document.getElementById("mensaje-pedido") as HTMLDivElement;

const abrirModal = (order: Order) => {
  editingOrder = order;

  (document.getElementById("modal-pedido-id") as HTMLElement).textContent      = `#${order.id}`;
  (document.getElementById("modal-pedido-cliente") as HTMLElement).textContent = order.usuario?.nombre ?? order.usuario?.mail ?? "–";
  (document.getElementById("modal-pedido-fecha") as HTMLElement).textContent   = new Date(order.fecha).toLocaleDateString("es-AR", { day: "numeric", month: "long", year: "numeric" });
  (document.getElementById("modal-pedido-pago") as HTMLElement).textContent    = order.formaPago.charAt(0) + order.formaPago.slice(1).toLowerCase();
  (document.getElementById("modal-pedido-total") as HTMLElement).textContent   = `$${order.total.toFixed(2)}`;
  (document.getElementById("modal-pedido-telefono") as HTMLElement).textContent = order.telefono ?? "N/A";
  (document.getElementById("modal-pedido-direccion") as HTMLElement).textContent = order.direccion ?? "N/A";
  selectEstado.value = order.estado;
  mensajePedido.innerHTML = "";

  const productosContainer = document.getElementById("modal-pedido-productos") as HTMLDivElement;
  productosContainer.innerHTML = order.detalles.map(d => `
    <div class="admin-order-product-row">
      <div class="admin-order-product-info">
        <strong class="admin-order-product-detail-title">${d.producto.nombre}</strong>
        <p class="admin-order-product-detail">Cantidad: ${d.cantidad} × $${d.producto.precio.toFixed(2)}</p>
      </div>
      <span class="admin-order-product-price">$${d.subTotal.toFixed(2)}</span>
    </div>
  `).join("");

  modal.classList.remove("admin-hidden");
};

const cerrarModal = () => {
  editingOrder = null;
  modal.classList.add("admin-hidden");
};

btnClose.addEventListener("click", cerrarModal);
modal.addEventListener("click", (e) => { if (e.target === modal) cerrarModal(); });

btnGuardar.addEventListener("click", async () => {
  if (!editingOrder) return;
  try {
    btnGuardar.disabled = true;
    btnGuardar.textContent = "Guardando...";
    await updateOrderStatus(editingOrder.id, selectEstado.value as Order["estado"]);
    cerrarModal();
    orders = await getOrders();
    renderizarPedidos(orders, "");
  } catch (error) {
    const msg = error instanceof Error ? error.message : "Error inesperado.";
    mensajePedido.innerHTML = `<p class="msg-error">${msg}</p>`;
  } finally {
    btnGuardar.disabled = false;
    btnGuardar.textContent = "Guardar";
  }
});

renderizarPedidos(orders, mensajeError);