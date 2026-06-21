import type { ErrorResponse, LoginResponse, RegisterUser, StoredUser, TokenClaims } from "../types";
import { clearStoredCategory, clearToken, getToken } from "../utils/localStorage";
import { navigate } from "../utils/navigate";

export const logout = () => {
  clearStoredCategory();
  clearToken();
  navigate("/src/pages/auth/login/login.html");
};

const baseUrl = "/api/auth";

export async function login(email: string, password: string) {

    const response = await fetch(`${baseUrl}/login`, {
      method: "POST",
      body: JSON.stringify({ mail: email, clave: password }),
    })
    if (!response.ok) {
      const error = await response.json() as ErrorResponse
      console.error("Error en la respuesta del servidor: ", error);
      throw new Error(error.detalles.join(", "));
    }
    const data = await response.json() as LoginResponse
      
    const accessToken = data.access_token;
    // Guardar el token en localStorage para mantener la sesión activa
    localStorage.setItem("accessToken", accessToken);    
    navigate("./index.html");
}

export async function registrar(nuevoUsuario: RegisterUser) {

  const response = await fetch(`${baseUrl}/registro`, {
    method: "POST",
    body: JSON.stringify({ 
      nombre: nuevoUsuario.nombre,
      apellido: nuevoUsuario.apellido,
      mail: nuevoUsuario.mail, 
      celular: nuevoUsuario.celular,
      clave: nuevoUsuario.clave, 
      confirmarClave: nuevoUsuario.confirmarClave 
    }),
  })
  if (!response.ok) {
    const error = await response.json() as ErrorResponse
    console.error("Error en la respuesta del servidor: ", error);
    throw new Error(error.detalles.join(", "));
  }
  const usuarioRegistrado = await response.json() as StoredUser;

  console.log(`Usuario registrado: ${usuarioRegistrado.mail}, rol: ${usuarioRegistrado.rol}`);
  login(nuevoUsuario.mail, nuevoUsuario.clave);
}

export const authHeaders = (): HeadersInit => {
  if (isTokenExpired()) {
    logout();
    return {};
  }
  const token = getToken();
  return {
    ...(token ? { "Authorization": `Bearer ${token}` } : {})
  };
}

export const isTokenExpired = (): boolean => {
  const token = getToken();
  if (!token) return true;

  const base64 = token.split(".")[1].replace(/-/g, "+").replace(/_/g, "/");
  const claims = JSON.parse(atob(base64)) as TokenClaims;

  return Date.now() >= claims.exp * 1000;
};