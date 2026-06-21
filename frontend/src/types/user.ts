export interface BaseUser {
    nombre: string;
    apellido: string;
    mail: string;
    celular?: string;
    direccion?: string;
    rol: Rol;
}

export interface StoredUser extends BaseUser {
    id: number;
}

export interface IUser extends Partial<BaseUser> {
    loggedIn: boolean;
    mail: string;
}

export interface RegisterUser extends Partial<BaseUser> {    
    mail: string;
    clave: string;
    confirmarClave: string;
}

export type Rol = "usuario" | "admin";
