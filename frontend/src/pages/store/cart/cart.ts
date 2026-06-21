import { createOrder } from "../../../api";
import type { CreateOrderDTO } from "../../../types";
import { clearCart, getCart, removeFromCart, updateQuantity } from "../../../utils";
import { actualizarContadorCarrito, showToast } from "../store";

const emptyCartButton = document.getElementById("vaciar-carrito") as HTMLButtonElement;
const summaryContainer = document.getElementById("cart-summary") as HTMLDivElement;

emptyCartButton.addEventListener("click", () => {
  clearCart();
  renderizarCarrito();
  actualizarContadorCarrito();
});

const renderizarCarrito = () => {
  const cart = getCart();
  const items = cart.items;
  const cartContainer = document.getElementById("cart-container") as HTMLDivElement;
  if (!cartContainer) return;

  actualizarResumen();
  actualizarContadorCarrito();
  
  if (items.length === 0) {
    cartContainer.innerHTML = `
      <div class="empty-state">
        <h3 class="empty-state-title">Carrito de compras vacío</h3>
        <p class="empty-state-subtitle">Vuelve al inicio para agregar productos</p>
      </div>`;
    return;
  }
  cartContainer.innerHTML = "";

  items.forEach((item) => {
    if(!item.product) return;
    const subtotal = item.product.precio * item.quantity;
    
    const article = document.createElement("article");
    article.classList.add("cart-item");
    article.innerHTML = `
      <img
        src="${item.product.imagen}"
        alt="${item.product.nombre}"
        class="cart-item-img"
      />
      <div class="cart-item-info">
        <h3 class="cart-item-name">${item.product.nombre}</h3>
        <p class="cart-item-description">${item.product.descripcion || ''}</p>
        <span class="cart-item-unit-price">$${item.product.precio.toLocaleString()} c/u</span>
      </div>
      <div class="cart-item-controls">
        <button class="cart-qty-btn btn-minus" data-id="${item.product.id}">−</button>
        <span class="cart-qty-value">${item.quantity}</span>
        <button class="cart-qty-btn btn-plus" data-id="${item.product.id}">+</button>
        <span class="cart-item-subtotal">$${subtotal.toLocaleString()}</span>
        <button class="cart-delete-btn btn-delete" data-id="${item.product.id}">🗑</button>
      </div>
    `;

    cartContainer.appendChild(article);

  });
  
  asignarBotonesCarrito();
};

const asignarBotonesCarrito = () => {
  // Botones de Sumar (+)
  document.querySelectorAll(".btn-plus").forEach(btn => {
    btn.addEventListener("click", (e) => {
      const id = parseInt((e.currentTarget as HTMLButtonElement).dataset.id!);
      updateQuantity(id, 1);
      renderizarCarrito();
    });
  });

  // Botones de Restar (-)
  document.querySelectorAll(".btn-minus").forEach(btn => {
    btn.addEventListener("click", (e) => {
      const id = parseInt((e.currentTarget as HTMLButtonElement).dataset.id!);
      updateQuantity(id, -1);
      renderizarCarrito();
    });
  });

  // Botones de Eliminar
  document.querySelectorAll(".btn-delete").forEach(btn => {
    btn.addEventListener("click", (e) => {
      const id = parseInt((e.currentTarget as HTMLButtonElement).dataset.id!);
      removeFromCart(id);
      renderizarCarrito();
    });
  });
};

const actualizarResumen = () => {
  const cart = getCart();

  const summarySubtotal = document.getElementById("summary-subtotal");
  const summaryEnvio = document.getElementById("summary-envio");
  const summaryTotal = document.getElementById("summary-total");

  if (!summarySubtotal || !summaryEnvio || !summaryTotal) return;

  if (cart.items.length === 0) {
    summaryContainer.style.display = "none";
    return;
  }

  const subtotal = cart.total;
  const envio = (subtotal > 5000 || subtotal === 0) ? 0 : 500;
  const total = subtotal + envio;

  summarySubtotal.textContent = `$${subtotal.toLocaleString()}`;
  summaryEnvio.textContent = subtotal === 0 ? "$0" : (envio === 0 ? "Gratis" : `$${envio.toLocaleString()}`);
  summaryTotal.textContent = `$${total.toLocaleString()}`;
};

// ── Modal checkout ────────────────────────────────────────
const modalCheckout   = document.getElementById("modal-checkout") as HTMLDivElement;
const checkoutForm    = document.getElementById("checkout-form") as HTMLFormElement;
const btnCheckout     = document.getElementById("btn-checkout") as HTMLButtonElement;
const btnCloseChk     = document.getElementById("btn-close-checkout") as HTMLButtonElement;
const checkoutTotal   = document.getElementById("checkout-total") as HTMLSpanElement;
const mensajeChk      = document.getElementById("mensaje-checkout") as HTMLDivElement;

const abrirCheckout = () => {
  const cart = getCart();
  if (!cart.items || cart.items.length === 0) return;

  const subtotal = cart.total;
  const envio    = subtotal > 5000 ? 0 : 500;
  checkoutTotal.textContent = `$${(subtotal + envio).toLocaleString()}`;

  mensajeChk.innerHTML = "";
  checkoutForm.reset();
  modalCheckout.classList.remove("admin-hidden");
};

const cerrarCheckout = () => modalCheckout.classList.add("admin-hidden");

btnCheckout.addEventListener("click", abrirCheckout);
btnCloseChk.addEventListener("click", cerrarCheckout);
modalCheckout.addEventListener("click", (e) => { if (e.target === modalCheckout) cerrarCheckout(); });

checkoutForm?.addEventListener("submit", async (e) => {
  e.preventDefault();
  const cart = getCart();
  if (!cart.items || cart.items.length === 0) return;

  const formData  = new FormData(checkoutForm);
  const btnSubmit = checkoutForm.querySelector("button[type=submit]") as HTMLButtonElement;

  const dto: CreateOrderDTO = {
    formaPago: formData.get("formaPago") as CreateOrderDTO["formaPago"],
    direccion: formData.get("direccion") as string,
    telefono: formData.get("telefono") as string,
    detalles: cart.items
      .filter(i => i.product)
      .map(i => ({ productoId: i.product!.id, cantidad: i.quantity })),
  };

  try {
    btnSubmit.disabled = true;
    btnSubmit.textContent = "Enviando...";
    await createOrder(dto);
    localStorage.removeItem("cart");
    actualizarContadorCarrito();
    cerrarCheckout();
    renderizarCarrito();
    showToast("¡Pedido realizado!", "Tu pedido está en camino 🎉");
  } catch (error) {
    const msg = error instanceof Error ? error.message : "Error inesperado.";
    mensajeChk.innerHTML = `<p class="msg-error">${msg}</p>`;
  } finally {
    btnSubmit.disabled = false;
    btnSubmit.textContent = "Confirmar Pedido";
  }
});

// Carga inicial
renderizarCarrito();