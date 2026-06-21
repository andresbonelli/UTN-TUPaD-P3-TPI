import type { ICategory, IUser, StoredUser, TokenClaims } from "../types";

export function getUser(): IUser | null {
  const accessToken = getToken();
  if (!accessToken) {
    return null;
  }
  const base64 = accessToken.split(".")[1].replace(/-/g, "+").replace(/_/g, "/");
  const claims = JSON.parse(atob(base64)) as TokenClaims;
  return {
    mail: claims.mail,
    rol: claims.rol.toLowerCase() as IUser["rol"],
    loggedIn: true,
  };
};

export function getUsers(): StoredUser[] {
  return localStorage.getItem("users") ? JSON.parse(localStorage.getItem("users") as string) : [];
}

export function storeCategory(category: ICategory): void {
  localStorage.setItem("selectedCategory", JSON.stringify(category));
}

export function getStoredCategory(): ICategory | null {
  const storedCategory = localStorage.getItem("selectedCategory");
  return storedCategory ? JSON.parse(storedCategory) : null;
}

export function clearStoredCategory(): void {
  localStorage.removeItem("selectedCategory");
}

export function getToken(): string | null {
  return localStorage.getItem("accessToken");
}

export function clearToken(): void {
  localStorage.removeItem("accessToken");
}