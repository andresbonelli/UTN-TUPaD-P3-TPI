/*
    Este script va a estar referenciado en todas las paginas y se va a encargar de redirigir al usuario 
    a la pagina que le corresponde segun su rol, o al login si no esta autenticado.
*/


import type { IUser } from "../types";
import { isTokenExpired, logout } from "../api/auth";
import { getUser } from "./localStorage";
import { navigate } from "./navigate";

export const interceptarCargaPagina = () => {
    const pathActual = window.location.pathname;
    const user: IUser = getUser() as IUser;
    
    // 1. Si no hay usuario o no esta authenticado: Mandar al login (Ruta desprotegida)
    if (!user || !user.loggedIn) {
      if (pathActual.includes("/auth/")) {
          return;
      }
      navigate("/src/pages/auth/login/login.html");
      return;
    }
    if (isTokenExpired()) {
        logout();
    }
    
    // 2. Hay usuario autenticado: definir la logica de redirección.
    if (!user.rol) {
        // Si el usuario no tiene rol definido, redirigir al login para que se autentique correctamente.
        navigate("/src/pages/auth/login/login.html");
        return;
    }
    const homeDestino = `/src/pages/${user.rol}/home/home.html`;
    const rutaRol = `/${user.rol}/`;
    // Si ya está en su propia carpeta (/admin/ o /usuario/) no redirigir, para evitar quedar en un bucle infinito.
    // Permitir a todos los usuarios autenticados acceder a la tienda
    if (pathActual.includes(rutaRol) || pathActual.includes("/store/")) {
        return;
    }
    // Si intenta entrar a una ruta que no corresponde a su rol o si está en el index.html raíz pero ya autenticado
    navigate(homeDestino);
  }