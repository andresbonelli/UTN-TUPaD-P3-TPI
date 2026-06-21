import type { ErrorResponse, ICategory } from "../types";
import { authHeaders } from "./auth";

const baseUrl = "/api/categorias";

export async function getCategories() {
  const response = await fetch(baseUrl, {
    method: "GET",
    headers: authHeaders(),
  });
  if (!response.ok) {
    const error = await response.json() as ErrorResponse
    console.error("Error en la respuesta del servidor: ", error);
    throw new Error(error.detalles.join(", "));
  }
  return await response.json() as ICategory[];
}

export async function createCategory(nombre: string, descripcion: string) {
  const response = await fetch(baseUrl, {
    method: "POST",
    headers: {
      ...authHeaders(),
      "Content-Type": "application/json",
    },
    body: JSON.stringify({ nombre, descripcion }),
  });
  if (!response.ok) {
    const error = await response.json() as ErrorResponse
    console.error("Error en la respuesta del servidor: ", error);
    throw new Error(error.detalles.join(", "));
  }
  return await response.json() as ICategory;
}

export async function updateCategory(id: number, nombre: string, descripcion: string) {
  const response = await fetch(`${baseUrl}/${id}`, {
    method: "PUT",
    headers: {
      ...authHeaders(),
      "Content-Type": "application/json",
    },
    body: JSON.stringify({ nombre, descripcion }),
  });
  if (!response.ok) {
    const error = await response.json() as ErrorResponse
    console.error("Error en la respuesta del servidor: ", error);
    throw new Error(error.detalles.join(", "));
  }
  return await response.json() as ICategory;
}

export async function deleteCategory(id: number) {
  const response = await fetch(`${baseUrl}/${id}`, {
    method: "DELETE",
    headers: authHeaders(),
  });
  if (!response.ok) {
    const error = await response.json() as ErrorResponse
    console.error("Error en la respuesta del servidor: ", error);
    throw new Error(error.detalles.join(", "));
  }
}