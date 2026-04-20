package com.nttdata.msvc_auth.service;

import com.nttdata.msvc_auth.dto.JwtResponse;
import com.nttdata.msvc_auth.dto.LoginRequest;
import com.nttdata.msvc_auth.dto.RegisterRequest;
import com.nttdata.msvc_auth.exception.InvalidCredentialsException;
import com.nttdata.msvc_auth.exception.UserAlreadyExistsException;
import com.nttdata.msvc_auth.model.User;
import com.nttdata.msvc_auth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final UserService userService;

    public void register(RegisterRequest registerRequest) {
        if (userService.userExists(registerRequest.getUsername())) {
            throw new UserAlreadyExistsException("El nombre de usuario ya existe: " + registerRequest.getUsername());
        }

        if (userService.emailExists(registerRequest.getEmail())) {
            throw new UserAlreadyExistsException("El correo electrónico ya existe: " + registerRequest.getEmail());
        }

        userService.createUser(
                registerRequest.getUsername(),
                registerRequest.getEmail(),
                registerRequest.getPassword(),
                registerRequest.getRole()
        );
    }

    public JwtResponse login(LoginRequest loginRequest) {
        User user = userRepository.findByUsername(loginRequest.getUsername())
                .orElseThrow(() -> new InvalidCredentialsException("Credenciales inválidas"));

        if (!user.getEnabled()) {
            throw new InvalidCredentialsException("El usuario está deshabilitado");
        }

        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPasswordHash())) {
            throw new InvalidCredentialsException("Credenciales inválidas");
        }

        String token = jwtService.generateToken(user.getId(), user.getUsername(), user.getEmail(), user.getRole());

        return JwtResponse.builder()
                .token(token)
                .type("Bearer")
                .userId(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .expiresIn(jwtService.getExpirationTime())
                .build();
    }

    public boolean validateToken(String token) {
        return jwtService.validateToken(token);
    }
}

