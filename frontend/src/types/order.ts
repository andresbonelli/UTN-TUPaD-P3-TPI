import type { Product } from "./product";
import type { StoredUser } from "./user";

 export interface Order {
    id: number;
    fecha: string;
    estado: OrderStatus;
    total: number;
    formaPago: PaymentMethod;
    detalles: OrderDetail[];
    telefono: string;
    direccion: string;
    usuario?: StoredUser;
}

export interface OrderDetail {
    cantidad: number;
    subTotal: number;
    producto: Product;
}

export interface CreateOrderDTO {
    telefono: string;
    direccion: string;
    formaPago: PaymentMethod;
    detalles: { productoId: number; cantidad: number }[];
}

export type OrderStatus = "PENDIENTE" | "CONFIRMADO" | "TERMINADO" | "CANCELADO";

export type PaymentMethod = "EFECTIVO" | "TARJETA" | "TRANSFERENCIA";