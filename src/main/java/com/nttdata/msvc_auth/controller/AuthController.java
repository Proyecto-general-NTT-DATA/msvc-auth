package com.nttdata.msvc_auth.controller;

import com.nttdata.msvc_auth.dto.JwtResponse;
import com.nttdata.msvc_auth.dto.LoginRequest;
import com.nttdata.msvc_auth.dto.RegisterRequest;
import com.nttdata.msvc_auth.dto.UserDTO;
import com.nttdata.msvc_auth.service.AuthService;
import com.nttdata.msvc_auth.service.JwtService;
import com.nttdata.msvc_auth.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserService userService;
    private final JwtService jwtService;

    /**
     * Registra un nuevo usuario en el sistema.
     *
     * @param registerRequest Datos del usuario a registrar
     * @return Respuesta de éxito o error
     */
    @PostMapping("/register")
    public ResponseEntity<String> register(@Valid @RequestBody RegisterRequest registerRequest) {
        authService.register(registerRequest);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body("Usuario registrado exitosamente");
    }

    /**
     * Autentica un usuario y devuelve un JWT.
     *
     * @param loginRequest Credenciales del usuario
     * @return JWT y datos del usuario
     */
    @PostMapping("/login")
    public ResponseEntity<JwtResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        JwtResponse jwtResponse = authService.login(loginRequest);
        return ResponseEntity.ok(jwtResponse);
    }

    /**
     * Valida un JWT.
     *
     * @param token Token JWT a validar
     * @return Estado de validación
     */
    @GetMapping("/validate")
    public ResponseEntity<Boolean> validateToken(@RequestParam String token) {
        boolean isValid = authService.validateToken(token);
        return ResponseEntity.ok(isValid);
    }

    /**
     * Obtiene información de un usuario por su ID.
     *
     * @param id ID del usuario
     * @return Datos del usuario
     */
    @GetMapping("/users/{id}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable String id) {
        UserDTO userDTO = userService.getUserById(id);
        return ResponseEntity.ok(userDTO);
    }

    /**
     * Obtiene información de un usuario por su nombre de usuario.
     *
     * @param username Nombre de usuario
     * @return Datos del usuario
     */
    @GetMapping("/users/by-username/{username}")
    public ResponseEntity<UserDTO> getUserByUsername(@PathVariable String username) {
        UserDTO userDTO = userService.getUserByUsername(username);
        return ResponseEntity.ok(userDTO);
    }
}

