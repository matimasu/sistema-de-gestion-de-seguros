package com.empresa.seguros.service;

import com.empresa.seguros.dto.auth.CambiarPasswordRequest;
import com.empresa.seguros.dto.auth.LoginRequest;
import com.empresa.seguros.dto.auth.LoginResponse;
import com.empresa.seguros.dto.auth.RefreshTokenRequest;
import com.empresa.seguros.model.Empleado;
import com.empresa.seguros.model.enums.Rol;
import com.empresa.seguros.repository.UsuarioRepository;
import com.empresa.seguros.security.JwtService;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private JwtService jwtService;
    @Mock
    private PasswordEncoder passwordEncoder;

    private AuthService authService;
    private Empleado usuario;

    @BeforeEach
    void setUp() {
        authService = new AuthService(authenticationManager, usuarioRepository, jwtService, passwordEncoder);

        usuario = new Empleado();
        usuario.setId(1L);
        usuario.setEmail("maria@productora.com");
        usuario.setPasswordHash("hash-actual");
        usuario.setRol(Rol.EMPLEADO);
        usuario.setActivo(true);
    }

    @Test
    void loginExitosoDevuelveAccessYRefreshToken() {
        when(usuarioRepository.findByEmail("maria@productora.com")).thenReturn(Optional.of(usuario));
        when(jwtService.generateAccessToken(usuario, 1L, "EMPLEADO")).thenReturn("access-token");
        when(jwtService.generateRefreshToken(usuario)).thenReturn("refresh-token");

        LoginResponse response = authService.login(new LoginRequest("maria@productora.com", "1234"));

        assertThat(response.getAccessToken()).isEqualTo("access-token");
        assertThat(response.getRefreshToken()).isEqualTo("refresh-token");
        assertThat(response.getUserId()).isEqualTo(1L);
        assertThat(response.getRol()).isEqualTo("EMPLEADO");
    }

    @Test
    void loginConCredencialesInvalidasPropagaLaExcepcion() {
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("Email o contraseña invalidos"));

        assertThatThrownBy(() -> authService.login(new LoginRequest("maria@productora.com", "mala")))
                .isInstanceOf(BadCredentialsException.class);
        verify(jwtService, never()).generateAccessToken(any(), any(), any());
    }

    @Test
    void refreshConTokenValidoDevuelveNuevoAccessToken() {
        when(jwtService.extractUsername("refresh-valido")).thenReturn("maria@productora.com");
        when(usuarioRepository.findByEmail("maria@productora.com")).thenReturn(Optional.of(usuario));
        when(jwtService.isTokenValid("refresh-valido", usuario)).thenReturn(true);
        when(jwtService.generateAccessToken(usuario, 1L, "EMPLEADO")).thenReturn("nuevo-access-token");

        LoginResponse response = authService.refresh(new RefreshTokenRequest("refresh-valido"));

        assertThat(response.getAccessToken()).isEqualTo("nuevo-access-token");
        assertThat(response.getRefreshToken()).isEqualTo("refresh-valido");
    }

    @Test
    void refreshConTokenExpiradoLanzaBadCredentialsYNoLaExcepcionDeJjwt() {
        // jjwt lanza JwtException al PARSEAR un token vencido, no al validarlo despues (bug real
        // que estos tests encontraron: antes de este fix, un refresh token vencido devolvia 500).
        when(jwtService.extractUsername("refresh-vencido")).thenThrow(new JwtException("expirado"));

        assertThatThrownBy(() -> authService.refresh(new RefreshTokenRequest("refresh-vencido")))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void refreshConTokenInvalidoLanzaBadCredentials() {
        when(jwtService.extractUsername("refresh-malo")).thenReturn("maria@productora.com");
        when(usuarioRepository.findByEmail("maria@productora.com")).thenReturn(Optional.of(usuario));
        when(jwtService.isTokenValid("refresh-malo", usuario)).thenReturn(false);

        assertThatThrownBy(() -> authService.refresh(new RefreshTokenRequest("refresh-malo")))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void refreshConUsuarioInactivoLanzaBadCredentials() {
        usuario.setActivo(false);
        when(jwtService.extractUsername("refresh-valido")).thenReturn("maria@productora.com");
        when(usuarioRepository.findByEmail("maria@productora.com")).thenReturn(Optional.of(usuario));
        when(jwtService.isTokenValid("refresh-valido", usuario)).thenReturn(true);

        assertThatThrownBy(() -> authService.refresh(new RefreshTokenRequest("refresh-valido")))
                .isInstanceOf(BadCredentialsException.class);
    }

    @Test
    void cambiarPasswordConActualCorrectaGuardaElNuevoHash() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("vieja", "hash-actual")).thenReturn(true);
        when(passwordEncoder.encode("nueva")).thenReturn("hash-nuevo");

        authService.cambiarPassword(usuario, new CambiarPasswordRequest("vieja", "nueva"));

        assertThat(usuario.getPasswordHash()).isEqualTo("hash-nuevo");
        verify(usuarioRepository).save(usuario);
    }

    @Test
    void cambiarPasswordConActualIncorrectaNoGuardaNada() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(usuario));
        when(passwordEncoder.matches("mala", "hash-actual")).thenReturn(false);

        assertThatThrownBy(() -> authService.cambiarPassword(usuario, new CambiarPasswordRequest("mala", "nueva")))
                .isInstanceOf(BadCredentialsException.class);
        verify(usuarioRepository, never()).save(any());
    }
}
