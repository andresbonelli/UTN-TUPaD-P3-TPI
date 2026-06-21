import type { ICategory, Order, Product } from "../../../types";
import { getCategories, getOrders, getProducts } from "../../../api";


// Obtener todos los productos, categorias y pedidos de la API (sin filtros)
let products: Product[] = [];
let orders: Order[] = [];
let categories: ICategory[] = [];
let mensajeError = "";

try {
  products = await getProducts();
  orders = await getOrders();
  categories = await getCategories();
} catch (error) {
  if (error instanceof Error) {
    mensajeError = error.message;
  }
}

// Calcular estadísticas
const totalCategorias = categories.length;

const totalProductos = products.length;
const totalProductosDisponibles = products.filter(p => p.disponible).length;
const totalProductosBajoStock = products.filter(p => p.stock > 0 && p.stock <= 10).length;
const totalProductosSinStock = products.filter(p => p.stock === 0).length;

const totalPedidos = orders.length;
const totalPedidosPendientes = orders.filter(o => o.estado === "PENDIENTE").length;
const totalPedidosEnPreparacion = orders.filter(o => o.estado === "CONFIRMADO").length;
const totalPedidosCompletados = orders.filter(o => o.estado === "TERMINADO").length;

const totalIngresos = orders.filter(o => o.estado === "TERMINADO").reduce((sum, o) => sum + o.total, 0);

// Si algún id no existe en el DOM simplemente no hace nada, sin romper el resto.
const setText = (id: string, value: string) => {
    const el = document.getElementById(id);
    if (el) el.textContent = value;
};

// Renderizar estadísticas en el DOM
const renderizarEstadisticas = () => {
    // mensaje de error conainer
    const errorContainer = document.getElementById("error-msg-container") as HTMLDivElement;
    if (mensajeError) {
        errorContainer.innerHTML = `
            <h3 class="admin-section-block-title">❌ Error</h3>
            <div class="admin-activity-feed" id="activity-feed">
            <p class="admin-activity-placeholder">${mensajeError}</p>
            </div>
        `;
        errorContainer.style.display = "block";
        return;
    } else {
        errorContainer.style.display = "none";
    }

    setText("stat-categorias",   totalCategorias.toString());
    setText("stat-productos",    totalProductos.toString());
    setText("stat-pedidos",      totalPedidos.toString());
    setText("stat-disponibles",  totalProductosDisponibles.toString());
    setText("quick-ingresos",    `$${totalIngresos.toFixed(2)}`);
    setText("quick-pendientes",  totalPedidosPendientes.toString());
    setText("quick-preparacion", totalPedidosEnPreparacion.toString());
    setText("quick-completados", totalPedidosCompletados.toString());
    setText("inv-total",         totalProductos.toString());
    setText("inv-disponibles",   totalProductosDisponibles.toString());
    setText("inv-bajo",          totalProductosBajoStock.toString());
    setText("inv-sin-stock",     totalProductosSinStock.toString());
  
};

renderizarEstadisticas();


