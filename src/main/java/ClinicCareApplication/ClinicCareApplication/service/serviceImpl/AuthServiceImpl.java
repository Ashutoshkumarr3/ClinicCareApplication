package ClinicCareApplication.ClinicCareApplication.service.serviceImpl;


import ClinicCareApplication.ClinicCareApplication.dto.auth.LoginRequest;
import ClinicCareApplication.ClinicCareApplication.dto.auth.LoginResponse;
import ClinicCareApplication.ClinicCareApplication.dto.auth.RegisterUserRequest;
import ClinicCareApplication.ClinicCareApplication.entity.User;
import ClinicCareApplication.ClinicCareApplication.enums.Role;
import ClinicCareApplication.ClinicCareApplication.repository.UserRepository;
import ClinicCareApplication.ClinicCareApplication.security.JwtTokenProvider;
import ClinicCareApplication.ClinicCareApplication.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    public void registerUser(RegisterUserRequest request) {
        // check if exists
        userRepository.findByEmail(request.getEmail()).ifPresent(u -> {
            throw new RuntimeException("Email already in use");
        });

        // default role if null
        Role role = request.getRole() != null ? request.getRole() : Role.ROLE_PATIENT;

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .active(true)
                .build();

        userRepository.save(user);
    }

    @Override
    public LoginResponse login(LoginRequest request) {

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        // successful
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String token = jwtTokenProvider.generateToken(
                user.getEmail(),
                user.getRole().name()
        );

        return new LoginResponse(token, "Bearer");

    }
}