import type { CreateProductDTO, ErrorResponse, Product } from "../types";
import { authHeaders } from "./auth";

const baseUrl = "/api/productos";

export async function getProducts() {
  const response = await fetch(baseUrl, {
    method: "GET",
    headers: authHeaders(),
  });
  if (!response.ok) {
    const error = await response.json() as ErrorResponse
    console.error("Error en la respuesta del servidor: ", error);
    throw new Error(error.detalles.join(", "));
  }
  return await response.json() as Product[];
}

export async function getProduct(id: number) {
  const response = await fetch(`${baseUrl}/${id}`, {
    method: "GET",
    headers: authHeaders(),
  });
  if (!response.ok) {
    const error = await response.json() as ErrorResponse
    console.error("Error en la respuesta del servidor: ", error);
    throw new Error(error.detalles.join(", "));
  }
  return await response.json() as Product;
}

export async function createProduct(data: CreateProductDTO) {
  console.log("Creando producto con datos: ", data);
  const response = await fetch(baseUrl, {
    method: "POST",
    headers: {
      ...authHeaders(),
      "Content-Type": "application/json",
    },
    body: JSON.stringify(data),
  });
  if (!response.ok) {
    const error = await response.json() as ErrorResponse
    console.error("Error en la respuesta del servidor: ", error);
    throw new Error(error.detalles.join(", "));
  }
  return await response.json() as Product;
}

export async function updateProduct(id: number, data: CreateProductDTO) {
  const response = await fetch(`${baseUrl}/${id}`, {
    method: "PUT",
    headers: {
      ...authHeaders(),
      "Content-Type": "application/json",
    },
    body: JSON.stringify(data),
  });
  if (!response.ok) {
    const error = await response.json() as ErrorResponse
    console.error("Error en la respuesta del servidor: ", error);
    throw new Error(error.detalles.join(", "));
  }
  return await response.json() as Product;
}

export async function deleteProduct(id: number) {
  const response = await fetch(`${baseUrl}/${id}`, {
    method: "DELETE",
    headers: authHeaders(),
  });
  if (!response.ok) {
    const error = await response.json() as ErrorResponse
    console.error("Error en la respuesta del servidor: ", error);
    throw new Error(error.detalles.join(", "));
  }
  return true;
}