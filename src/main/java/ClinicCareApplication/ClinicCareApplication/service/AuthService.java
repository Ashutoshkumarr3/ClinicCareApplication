package ClinicCareApplication.ClinicCareApplication.service;


import ClinicCareApplication.ClinicCareApplication.dto.auth.LoginRequest;
import ClinicCareApplication.ClinicCareApplication.dto.auth.LoginResponse;
import ClinicCareApplication.ClinicCareApplication.dto.auth.RegisterUserRequest;

public interface AuthService {
    void registerUser(RegisterUserRequest request);
    LoginResponse login(LoginRequest request);
}