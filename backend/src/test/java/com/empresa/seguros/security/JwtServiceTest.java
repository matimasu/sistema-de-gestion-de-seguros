package com.empresa.seguros.security;

import com.empresa.seguros.model.Empleado;
import com.empresa.seguros.model.enums.Rol;
import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JwtServiceTest {

    private JwtService jwtService;
    private Empleado usuario;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secret", "un-secreto-de-prueba-bastante-largo-1234567890");
        ReflectionTestUtils.setField(jwtService, "accessTokenExpirationMs", 3600000L);
        ReflectionTestUtils.setField(jwtService, "refreshTokenExpirationMs", 604800000L);

        usuario = new Empleado();
        usuario.setId(7L);
        usuario.setEmail("maria@productora.com");
        usuario.setRol(Rol.EMPLEADO);
    }

    @Test
    void generateAccessTokenIncluyeUserIdYRolComoClaims() {
        String token = jwtService.generateAccessToken(usuario, usuario.getId(), usuario.getRol().name());

        assertThat(jwtService.extractUsername(token)).isEqualTo("maria@productora.com");
        assertThat(jwtService.extractUserId(token)).isEqualTo(7L);
        assertThat(jwtService.extractRol(token)).isEqualTo("EMPLEADO");
    }

    @Test
    void isTokenValidEsTrueParaElMismoUsuario() {
        String token = jwtService.generateAccessToken(usuario, usuario.getId(), usuario.getRol().name());
        assertThat(jwtService.isTokenValid(token, usuario)).isTrue();
    }

    @Test
    void isTokenValidEsFalseParaOtroUsuario() {
        String token = jwtService.generateAccessToken(usuario, usuario.getId(), usuario.getRol().name());

        Empleado otro = new Empleado();
        otro.setEmail("otro@productora.com");
        otro.setRol(Rol.EMPLEADO);

        assertThat(jwtService.isTokenValid(token, otro)).isFalse();
    }

    @Test
    void unTokenYaExpiradoLanzaExpiredJwtExceptionAlParsear() {
        // jjwt valida el vencimiento al parsear el token (no despues, como al llamar isTokenValid):
        // quien use JwtService debe atrapar esta excepcion (ver AuthService.refresh).
        ReflectionTestUtils.setField(jwtService, "accessTokenExpirationMs", -1000L);
        String token = jwtService.generateAccessToken(usuario, usuario.getId(), usuario.getRol().name());

        assertThatThrownBy(() -> jwtService.isTokenValid(token, usuario))
                .isInstanceOf(ExpiredJwtException.class);
    }

    @Test
    void generateRefreshTokenNoIncluyeRolComoClaim() {
        String token = jwtService.generateRefreshToken(usuario);

        assertThat(jwtService.extractUsername(token)).isEqualTo("maria@productora.com");
        assertThat(jwtService.extractRol(token)).isNull();
    }
}
