package com.tup.programacion3.service;

import com.tup.programacion3.dto.auth.LoginRequestDTO;
import com.tup.programacion3.dto.auth.LoginResponseDTO;
import com.tup.programacion3.dto.usuario.UsuarioRegistroRequestDTO;
import com.tup.programacion3.dto.usuario.UsuarioResponseDTO;
import com.tup.programacion3.exception.CredencialesInvalidasException;
import com.tup.programacion3.exception.EntidadExistenteException;

public interface AuthService {
    UsuarioResponseDTO registro(UsuarioRegistroRequestDTO request) throws EntidadExistenteException;
    LoginResponseDTO login(LoginRequestDTO request) throws CredencialesInvalidasException;
}
