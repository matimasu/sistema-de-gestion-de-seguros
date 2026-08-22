package com.empresa.seguros.config;

import com.empresa.seguros.model.Administrador;
import com.empresa.seguros.model.enums.Rol;
import com.empresa.seguros.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Si la base esta vacia (sin ningun usuario), crea un Administrador inicial
 * con las credenciales de application.yml (app.admin-seed.*), para poder
 * loguearse la primera vez y despues crear Empleados/Clientes desde la API.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AdminSeeder implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin-seed.email}")
    private String adminEmail;

    @Value("${app.admin-seed.password}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() > 0) {
            return;
        }

        Administrador admin = new Administrador();
        admin.setEmail(adminEmail);
        admin.setPasswordHash(passwordEncoder.encode(adminPassword));
        admin.setRol(Rol.ADMINISTRADOR);
        admin.setActivo(true);
        usuarioRepository.save(admin);

        log.info("======================================================================");
        log.info(" Admin inicial creado -> email: {}", adminEmail);
        log.info(" La contrasena es la definida en ADMIN_PASSWORD (o el valor por defecto documentado en el README).");
        log.info(" Cambiala despues de tu primer login con PUT /api/auth/me/password");
        log.info("======================================================================");
    }
}
