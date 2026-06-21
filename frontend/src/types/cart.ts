import type { Product } from ".";

export interface Cart {
    items: CartItem[];
    total: number;
}


export interface CartItem {
    product: Product;
    quantity: number;
    subtotal: number;
}