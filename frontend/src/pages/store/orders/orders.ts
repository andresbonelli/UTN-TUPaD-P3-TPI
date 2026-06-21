import type { Order } from "../../../types";
import { getUserOrders } from "../../../api";

let orders: Order[] = [];
let mensajeError = "";

try {
  orders = await getUserOrders();
} catch (error) {
  if (error instanceof Error) mensajeError = error.message;
}

// Utilidades 
const estadoBadge = (estado: string) => {
  const cls:   Record<string, string> = { PENDIENTE: "order-badge--yellow", CONFIRMADO: "order-badge--blue", TERMINADO: "order-badge--green", CANCELADO: "order-badge--red" };
  const label: Record<string, string> = { PENDIENTE: "Pendiente", CONFIRMADO: "Confirmado", TERMINADO: "Terminado", CANCELADO: "Cancelado" };
  return `<span class="order-badge ${cls[estado] ?? ''}">${label[estado] ?? estado}</span>`;
};

const statusMsg: Record<string, { icon: string; text: string; sub: string; cls: string }> = {
  PENDIENTE:  { icon: "⏳", text: "Tu pedido está siendo procesado",  sub: "Te notificaremos cuando esté listo para la entrega.", cls: "popup-msg--yellow" },
  CONFIRMADO: { icon: "🍳", text: "Tu pedido está en preparación",    sub: "Pronto estará listo.",                             cls: "popup-msg--blue"   },
  TERMINADO:  { icon: "✅", text: "¡Tu pedido fue entregado!",        sub: "Gracias por tu compra.",                          cls: "popup-msg--green"  },
  CANCELADO:  { icon: "❌", text: "Tu pedido fue cancelado",          sub: "Contactate con nosotros si tenés dudas.",         cls: "popup-msg--red"    },
};

// Renderizar cards con pedidos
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
        <h3 class="empty-state-title">No tenés pedidos</h3>
        <p class="empty-state-subtitle">Cuando realices un pedido aparecerá aquí</p>
      </div>`;
    return;
  }

  pedidos.forEach((o) => {
    const fecha    = new Date(o.fecha).toLocaleString("es-AR", { dateStyle: "medium", timeStyle: "short" });
    const items    = o.detalles.map(d => `• ${d.producto.nombre} (x${d.cantidad})`).join(" ");
    const card     = document.createElement("div");
    card.classList.add("order-card");
    card.innerHTML = `
      <div class="order-card-main">
        <div class="order-card-info">
          <span class="order-card-id">Pedido #${o.id}</span>
          <span class="order-card-meta">🗓 ${fecha}</span>
        </div>
        ${estadoBadge(o.estado)}
      </div>
      <div class="order-card-middle">
        <span class="order-card-meta">${items}</span>
      </div>
      <div class="order-card-footer">
        <span class="order-card-products">📦 ${o.detalles.length} producto(s)</span>
        <span class="order-card-total">$${o.total.toLocaleString()}</span>
      </div>
    `;
    card.addEventListener("click", () => abrirModal(o));
    container.appendChild(card);
  });
};

// Filtrar Pedidos por estado
document.getElementById("filtro-estado")?.addEventListener("change", (e) => {
  const estado = (e.target as HTMLSelectElement).value;
  renderizarPedidos(estado ? orders.filter(o => o.estado === estado) : orders, "");
});

// MOdal con detalle de pedido
const modal    = document.getElementById("popup-modal") as HTMLDivElement;
const btnClose = document.getElementById("btn-close-modal") as HTMLButtonElement;

const set = (id: string, val: string) => {
  const el = document.getElementById(id);
  if (el) el.textContent = val;
};

const abrirModal = (order: Order) => {
  const fecha    = new Date(order.fecha).toLocaleString("es-AR", { dateStyle: "long", timeStyle: "short" });

  set("modal-pedido-id", `#${order.id}`);
  set("modal-fecha",     fecha);
  set("modal-direccion", order.usuario?.direccion ?? "N/A");
  set("modal-telefono",  order.usuario?.celular ?? "N/A");
  set("modal-pago",      order.formaPago.charAt(0) + order.formaPago.slice(1).toLowerCase());
  set("modal-total",     `$${order.total.toLocaleString()}`);
  set("modal-telefono", order.telefono ?? "N/A");
  set("modal-direccion", order.direccion ?? "N/A");

  // badge
  const badgeEl = document.getElementById("popup-estado-badge") as HTMLElement;
  badgeEl.innerHTML = estadoBadge(order.estado);

  // productos
  const productosEl = document.getElementById("popup-productos") as HTMLDivElement;
  productosEl.innerHTML = order.detalles.map(d => `
    <div class="admin-order-product-row">
      <div class="admin-order-product-info">
        <strong class="admin-order-product-detail-title">${d.producto.nombre}</strong>
        <p class="admin-order-product-detail">Cantidad: ${d.cantidad} × $${d.producto.precio.toFixed(2)}</p>
      </div>
      <span class="admin-order-product-price">$${d.subTotal.toFixed(2)}</span>
    </div>
  `).join("");

  // mensaje de estado
  const msg = statusMsg[order.estado];
  const msgEl = document.getElementById("popup-status-msg") as HTMLDivElement;
  msgEl.innerHTML = msg ? `
    <div class="popup-status-msg ${msg.cls}">
      <strong>${msg.icon} ${msg.text}</strong>
      <p>${msg.sub}</p>
    </div>` : "";

  modal.classList.remove("admin-hidden");
};

const cerrarModal = () => modal.classList.add("admin-hidden");
btnClose.addEventListener("click", cerrarModal);
modal.addEventListener("click", (e) => { if (e.target === modal) cerrarModal(); });

renderizarPedidos(orders, mensajeError);