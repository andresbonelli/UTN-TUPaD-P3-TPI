// Logica compartida del panel de Admin

import { logout } from "../../api";
import type { IUser } from "../../types";
import { getUser } from "../../utils";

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