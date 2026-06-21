import type { CreateOrderDTO, ErrorResponse, Order, OrderStatus } from "../types";
import { authHeaders } from "./auth";

const baseUrl = "/api/pedidos";

export async function getOrders() {
  const response = await fetch(baseUrl, {
    method: "GET",
    headers: authHeaders(),
  });
  if (!response.ok) {
    const error = await response.json() as ErrorResponse
    console.error("Error en la respuesta del servidor: ", error);
    throw new Error(error.detalles.join(", "));
  }
  return await response.json() as Order[];
}

export async function getUserOrders() {
  const response = await fetch(`${baseUrl}/usuario`, {
    method: "GET",
    headers: authHeaders(),
  });
  if (!response.ok) {
    const error = await response.json() as ErrorResponse
    console.error("Error en la respuesta del servidor: ", error);
    throw new Error(error.detalles.join(", "));
  }
  return await response.json() as Order[];
}

export async function createOrder(data: CreateOrderDTO) {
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
  return await response.json() as Order;
}

export async function updateOrderStatus(orderId: number, newStatus: OrderStatus) {
  const response = await fetch(`${baseUrl}/${orderId}/estado`, {
    method: "PATCH",
    headers: {
      ...authHeaders(),
      "Content-Type": "application/json",
    },
    body: JSON.stringify({ estado: newStatus }),
  });
  if (!response.ok) {
    const error = await response.json() as ErrorResponse
    console.error("Error en la respuesta del servidor: ", error);
    throw new Error(error.detalles.join(", "));
  }
  return await response.json() as Order;
}

export async function updateOrder(orderId: number, updatedData: Partial<Order>) {
  const response = await fetch(`${baseUrl}/${orderId}`, {
    method: "PUT",
    headers: {
      ...authHeaders(),
      "Content-Type": "application/json",
    },
    body: JSON.stringify(updatedData),
  });
  if (!response.ok) {
    const error = await response.json() as ErrorResponse
    console.error("Error en la respuesta del servidor: ", error);
    throw new Error(error.detalles.join(", "));
  }
  return await response.json() as Order;
}