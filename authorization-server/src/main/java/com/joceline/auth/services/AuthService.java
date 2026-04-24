package com.joceline.auth.services;

import com.joceline.auth.dto.LoginRequest;
import com.joceline.auth.dto.TokenResponse;

public interface AuthService {

	TokenResponse autenticar(LoginRequest request) throws Exception;
}
