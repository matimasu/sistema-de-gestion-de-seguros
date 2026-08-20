package com.empresa.seguros.controller;

import com.empresa.seguros.dto.auth.CambiarPasswordRequest;
import com.empresa.seguros.dto.auth.LoginRequest;
import com.empresa.seguros.dto.auth.LoginResponse;
import com.empresa.seguros.dto.auth.RefreshTokenRequest;
import com.empresa.seguros.model.Usuario;
import com.empresa.seguros.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticacion")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Login: devuelve accessToken (JWT) y refreshToken")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/refresh")
    @Operation(summary = "Renueva el accessToken a partir de un refreshToken valido")
    public ResponseEntity<LoginResponse> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(authService.refresh(request));
    }

    @PutMapping("/me/password")
    @Operation(summary = "Cualquier usuario autenticado cambia su propia contraseña")
    public ResponseEntity<Void> cambiarPassword(@AuthenticationPrincipal Usuario usuario,
                                                 @Valid @RequestBody CambiarPasswordRequest request) {
        authService.cambiarPassword(usuario, request);
        return ResponseEntity.noContent().build();
    }
}
