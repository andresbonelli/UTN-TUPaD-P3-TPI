import type { ICategory } from "./category";

export interface Product {
    id: number;
    createdAt: string;
    nombre: string;
    precio: number;
    descripcion: string;
    stock: number;
    imagen: string;
    disponible: boolean;
    categoria: ICategory;
}

export type CreateProductDTO = Omit<Product, "id" | "categoria" | "eliminado" | "createdAt"> & { categoriaId: number };