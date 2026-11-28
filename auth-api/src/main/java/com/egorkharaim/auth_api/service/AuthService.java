package com.egorkharaim.auth_api.service;

import com.egorkharaim.auth_api.dto.RegisterRequest;
import com.egorkharaim.auth_api.dto.LoginRequest;
import com.egorkharaim.auth_api.dto.LoginResponse;

public interface AuthService {
    void register(RegisterRequest request);
    LoginResponse login(LoginRequest request);
}
