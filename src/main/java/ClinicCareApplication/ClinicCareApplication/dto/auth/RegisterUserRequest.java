package ClinicCareApplication.ClinicCareApplication.dto.auth;

import ClinicCareApplication.ClinicCareApplication.enums.Role;
import lombok.Data;

@Data
public class RegisterUserRequest {
    private String name;
    private String email;
    private String password;
    private Role role; // ROLE_DOCTOR / ROLE_RECEPTIONIST / ROLE_PATIENT
}
