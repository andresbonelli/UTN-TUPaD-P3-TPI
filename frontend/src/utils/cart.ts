// funciones de agregar producto, eliminar producto, actualizar cantidad, vaciar carrito, etc. se encuentran en src/pages/store/cart/cart.ts
import { showToast } from "../pages/store/store.ts";
import type { Cart, CartItem, Product } from "../types";

export function getCart(): Cart {
  const storedCart = localStorage.getItem("cart");
  return storedCart ? JSON.parse(storedCart) : { items: [], total: 0 };
}

export function clearCart() {
    localStorage.removeItem("cart");
    showToast("Carrito vaciado", "");
}

export function addToCart(producto: Product, qty: number) {
  const cart = getCart();
  const existingItem = cart.items.find(item => item.product?.id === producto.id);

  if (existingItem) {
    if (existingItem.quantity >= existingItem.product!.stock) {
      showToast("No hay mas unidades disponibles", existingItem.product!.nombre);
      return;
    }
    existingItem.quantity += qty;
  } else {
    const nuevoItem: CartItem = {
      product: producto,
      quantity: qty,
      subtotal: producto.precio * qty
    };
    cart.items.push(nuevoItem);
  }

  updateTotal(cart);

  localStorage.setItem("cart", JSON.stringify(cart));
  showToast("Producto agregado al carrito", producto.nombre);
};

export function updateQuantity(productId: number, qty: number) {
    const cart = getCart();
    const item = cart.items.find(i => i.product?.id === productId);
    if (!item || !item.product) {
        console.error("Producto no encontrado en el carrito");
        return;
    }
    if (item.quantity + qty > item.product.stock) {
        showToast("No hay mas unidades disponibles", item.product!.nombre);
        return;
    }
    item.quantity += qty;
    item.subtotal = item.product.precio * item.quantity;
    if (item.quantity <= 0) {
        removeFromCart(productId);
        return;
    }
    updateTotal(cart);
    localStorage.setItem("cart", JSON.stringify(cart));
}

export function removeFromCart(productId: number) {
  const cart = getCart();
  const product: Product | undefined = cart.items.find(i => i.product?.id === productId)?.product;
  const newItems = cart.items.filter(i => i.product?.id !== productId);
  cart.items = newItems;
  updateTotal(cart);
  localStorage.setItem("cart", JSON.stringify(cart));
  showToast("Producto eliminado del carrito", product?.nombre || "");
}

function updateTotal(cart: Cart) {
    cart.total = cart.items.reduce((acc, item) => acc + (item.product!.precio * item.quantity), 0);
}

