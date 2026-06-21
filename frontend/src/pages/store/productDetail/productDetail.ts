import type { Product } from "../../../types";
import { getProduct } from "../../../api";
import { actualizarContadorCarrito, showToast } from "../store";
import { addToCart } from "../../../utils";

// Obtener id producto de la URL
const params    = new URLSearchParams(window.location.search);
const productId = parseInt(params.get("id") ?? "");
const container = document.getElementById("product-detail-container") as HTMLElement;

if (!productId) {
  container.innerHTML = `<div class="empty-state"><h3 class="empty-state-title">Producto no encontrado</h3></div>`;
} else {
  let product: Product | null = null;

  try {
    product = await getProduct(productId);
  } catch (error) {
    const msg = error instanceof Error ? error.message : "Error inesperado.";
    container.innerHTML = `<div class="empty-state"><h3 class="empty-state-title">❌ ${msg}</h3></div>`;
  }

  if (product) {
    document.title = `${product.nombre} - Food Store`;

    const disponible = product.disponible && product.stock > 0;

    const categoria = product.categoria.nombre ?? "";
    const badge = disponible
      ? `<span class="product-badge available">Disponible (Stock: ${product.stock})</span>`
      : `<span class="product-badge unavailable">Sin stock</span>`;

    container.innerHTML = `
      <div class="detail-img-wrapper">
        <img src="${product.imagen}" alt="${product.nombre}" class="detail-img" />
      </div>

      <div class="detail-info">
        <span class="product-category-tag">${categoria}</span>
        <h1 class="detail-name">${product.nombre}</h1>
        <span class="detail-price">$${product.precio.toLocaleString()}</span>
        ${badge}
        <p class="detail-description">${product.descripcion ?? ""}</p>

        <div class="detail-qty-row">
          <span class="detail-qty-label">Cantidad:</span>
          <div class="detail-qty-controls">
            <button id="btn-minus" class="cart-qty-btn" type="button" ${!disponible ? "disabled" : ""}>-</button>
            <span id="qty-value" class="cart-qty-value">1</span>
            <button id="btn-plus"  class="cart-qty-btn" type="button" ${!disponible ? "disabled" : ""}>+</button>
          </div>
        </div>

        <div class="detail-actions">
          <button id="btn-add-cart" class="btn-submit detail-btn-add" type="button" ${!disponible ? "disabled" : ""}>
            🛒 Agregar al Carrito
          </button>
          <button id="btn-back" class="btn-logout detail-btn-back" type="button">← Volver</button>
        </div>
      </div>
    `;

    // Cantidad 
    let qty = 1;
    const qtyEl   = document.getElementById("qty-value") as HTMLSpanElement;
    const btnMinus = document.getElementById("btn-minus") as HTMLButtonElement;
    const btnPlus  = document.getElementById("btn-plus")  as HTMLButtonElement;

    btnMinus.addEventListener("click", () => {
      if (qty <= 1) return;
      qty--;
      qtyEl.textContent = qty.toString();
    });

    btnPlus.addEventListener("click", () => {
      if (qty >= product.stock) {
        showToast("No hay mas unidades disponibles", product.nombre);
        return;
      }
      qty++;
      qtyEl.textContent = qty.toString();
    });

    // Agregar al carrito
    document.getElementById("btn-add-cart")?.addEventListener("click", () => {
      addToCart(product, qty);
      actualizarContadorCarrito();
    });

    // Volver
    document.getElementById("btn-back")?.addEventListener("click", () => {
      history.length > 1 ? history.back() : location.href = "/src/pages/store/home/home.html";
    });
  }
}