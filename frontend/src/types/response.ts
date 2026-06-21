export interface ErrorResponse {
    timestamp: string;
    status: number;
    error: string;
    detalles: string[];
}

export interface LoginResponse {
    access_token: string;
    expires_in: number;
    token_type: string;
    scope: string;
}

export interface TokenClaims {
    mail: string;
    rol: string;
    exp: number;
    iat: number;
}