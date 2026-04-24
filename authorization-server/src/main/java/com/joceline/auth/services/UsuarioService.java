package com.joceline.auth.services;

import java.util.Set;

import com.joceline.auth.dto.UsuarioRequest;
import com.joceline.auth.dto.UsuarioResponse;

public interface UsuarioService {

    Set<UsuarioResponse> listar();

    UsuarioResponse registrar(UsuarioRequest request);

    UsuarioResponse eliminar(String username);
}

