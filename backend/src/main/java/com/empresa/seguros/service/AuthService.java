package com.empresa.seguros.service;

import com.empresa.seguros.dto.auth.CambiarPasswordRequest;
import com.empresa.seguros.dto.auth.LoginRequest;
import com.empresa.seguros.dto.auth.LoginResponse;
import com.empresa.seguros.dto.auth.RefreshTokenRequest;
import com.empresa.seguros.model.Cliente;
import com.empresa.seguros.model.Empleado;
import com.empresa.seguros.model.Usuario;
import com.empresa.seguros.repository.UsuarioRepository;
import com.empresa.seguros.security.JwtService;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UsuarioRepository usuarioRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;

    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Email o contraseña invalidos"));

        String accessToken = jwtService.generateAccessToken(usuario, usuario.getId(), usuario.getRol().name());
        String refreshToken = jwtService.generateRefreshToken(usuario);

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .userId(usuario.getId())
                .email(usuario.getEmail())
                .rol(usuario.getRol().name())
                .nombreCompleto(nombreCompleto(usuario))
                .build();
    }

    public LoginResponse refresh(RefreshTokenRequest request) {
        Usuario usuario;
        try {
            String email = jwtService.extractUsername(request.getRefreshToken());
            usuario = usuarioRepository.findByEmail(email)
                    .orElseThrow(() -> new BadCredentialsException("Refresh token invalido"));
            if (!jwtService.isTokenValid(request.getRefreshToken(), usuario)) {
                throw new BadCredentialsException("Refresh token invalido o expirado");
            }
        } catch (JwtException ex) {
            // Token expirado/malformado/con firma invalida: jjwt lanza al parsear, no al validar.
            throw new BadCredentialsException("Refresh token invalido o expirado");
        }
        if (!usuario.isActivo()) {
            throw new BadCredentialsException("Usuario inactivo");
        }

        String accessToken = jwtService.generateAccessToken(usuario, usuario.getId(), usuario.getRol().name());

        return LoginResponse.builder()
                .accessToken(accessToken)
                .refreshToken(request.getRefreshToken())
                .tokenType("Bearer")
                .userId(usuario.getId())
                .email(usuario.getEmail())
                .rol(usuario.getRol().name())
                .nombreCompleto(nombreCompleto(usuario))
                .build();
    }

    @Transactional
    public void cambiarPassword(Usuario usuarioAutenticado, CambiarPasswordRequest request) {
        Usuario usuario = usuarioRepository.findById(usuarioAutenticado.getId())
                .orElseThrow(() -> new BadCredentialsException("Usuario no encontrado"));

        if (!passwordEncoder.matches(request.getPasswordActual(), usuario.getPassword())) {
            throw new BadCredentialsException("La contraseña actual es incorrecta");
        }

        usuario.setPasswordHash(passwordEncoder.encode(request.getPasswordNueva()));
        usuarioRepository.save(usuario);
    }

    public static String nombreCompleto(Usuario usuario) {
        if (usuario instanceof Cliente) {
            return com.empresa.seguros.mapper.NombreHelper.nombreCliente((Cliente) usuario);
        }
        if (usuario instanceof Empleado empleado) {
            return empleado.getEmail() + (empleado.getLegajo() != null ? " (legajo " + empleado.getLegajo() + ")" : "");
        }
        return usuario.getEmail();
    }
}
