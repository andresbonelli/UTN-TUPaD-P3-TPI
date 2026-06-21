// Logica compartida del Store

import { logout } from "../../api";
import type { IUser } from "../../types";
import { getCart, getUser } from "../../utils";

const buttonLogout = document.getElementById(
  "logoutButton"
) as HTMLButtonElement;
buttonLogout?.addEventListener("click", () => {
  logout();
});

// Cargar nombre de usuario al navbar y mostrar link de admin si corresponde
const navbar = document.getElementById("navbar-links") as HTMLDivElement;
const userNameElement = document.getElementById("navbar-username") as HTMLSpanElement;
const usuario: IUser = getUser() as IUser;

if (usuario) {
  userNameElement.textContent = usuario.mail;
  if (usuario.rol === "admin") {
    const adminLink = document.createElement("a");
    adminLink.href = "/src/pages/admin/home/home.html";
    adminLink.textContent = "Administracion";
    adminLink.classList.add("nav-link");
    navbar?.appendChild(adminLink);
  }
}

export const actualizarContadorCarrito = () => {
  const contador = document.getElementById("cart-badge") as HTMLSpanElement;
  if (!contador) return;
  const cart = getCart();
  const totalItems = cart.items.reduce((acc, item) => acc + item.quantity, 0);
  contador.textContent = totalItems.toString();
};

const toastContainer = document.createElement('div');
toastContainer.classList.add('toast-container');
document.body.appendChild(toastContainer);

export const showToast = (titulo: string, nombre: string) => {
  const toast = document.createElement('div');
  toast.classList.add('toast');
  toast.innerHTML = `
    <div class="toast-title">${titulo}</div>
    <div class="toast-sub">${nombre}</div>
  `;
  toastContainer.appendChild(toast);
  requestAnimationFrame(() => {
    requestAnimationFrame(() => toast.classList.add('show'));
  });
  setTimeout(() => {
    toast.classList.remove('show');
    toast.classList.add('hide');
    toast.addEventListener('transitionend', () => toast.remove(), { once: true });
  }, 2800);
};

actualizarContadorCarrito();