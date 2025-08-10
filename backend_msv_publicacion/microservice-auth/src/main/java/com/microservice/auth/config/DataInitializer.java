package com.microservice.auth.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.microservice.auth.entity.Autor;
import com.microservice.auth.entity.Rol;
import com.microservice.auth.persistence.AutorRepository;
import com.microservice.auth.persistence.RolRepository;
import org.springframework.context.annotation.Lazy;
import java.util.Set;

@Component
public class DataInitializer implements ApplicationRunner {

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private AutorRepository autorRepository;

    @Autowired
    @Lazy
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        initializeRoles();
        initializeDefaultUsers();
    }

    private void initializeRoles() {
        String[] defaultRoles = {
            "ROLE_AUTOR", 
            "ROLE_REVISOR", 
            "ROLE_EDITOR", 
            "ROLE_ADMIN", 
            "ROLE_LECTOR"
        };

        for (String roleName : defaultRoles) {
            if (!rolRepository.existsByNombre(roleName)) {
                Rol rol = Rol.builder()
                    .nombre(roleName)
                    .build();
                rolRepository.save(rol);
                System.out.println("Rol creado: " + roleName);
            }
        }
    }

    private void initializeDefaultUsers() {
        // Usuario Administrador por defecto
        if (!autorRepository.existsByEmail("admin@editorial.com")) {
            Rol adminRole = rolRepository.findByNombre("ROLE_ADMIN")
                .orElseThrow(() -> new RuntimeException("Rol ADMIN no encontrado"));

            Autor admin = Autor.builder()
                .nombres("Admin")
                .apellidos("Sistema")
                .email("admin@editorial.com")
                .password(passwordEncoder.encode("admin123"))
                .afiliacion("Sistema Editorial")
                .biografia("Administrador del sistema")
                .roles(Set.of(adminRole))
                .activo(true)
                .build();

            autorRepository.save(admin);
            System.out.println("Usuario administrador creado: admin@editorial.com / admin123");
        }

        // Usuario Editor por defecto
        if (!autorRepository.existsByEmail("editor@editorial.com")) {
            Rol editorRole = rolRepository.findByNombre("ROLE_EDITOR")
                .orElseThrow(() -> new RuntimeException("Rol EDITOR no encontrado"));

            Autor editor = Autor.builder()
                .nombres("Editor")
                .apellidos("Principal")
                .email("editor@editorial.com")
                .password(passwordEncoder.encode("editor123"))
                .afiliacion("Editorial Científica")
                .biografia("Editor principal de la revista")
                .roles(Set.of(editorRole))
                .activo(true)
                .build();

            autorRepository.save(editor);
            System.out.println("Usuario editor creado: editor@editorial.com / editor123");
        }

        // Usuario Revisor por defecto
        if (!autorRepository.existsByEmail("revisor@editorial.com")) {
            Rol revisorRole = rolRepository.findByNombre("ROLE_REVISOR")
                .orElseThrow(() -> new RuntimeException("Rol REVISOR no encontrado"));

            Autor revisor = Autor.builder()
                .nombres("Revisor")
                .apellidos("Experto")
                .email("revisor@editorial.com")
                .password(passwordEncoder.encode("revisor123"))
                .afiliacion("Universidad de Ciencias")
                .biografia("Revisor especializado en investigación")
                .roles(Set.of(revisorRole))
                .activo(true)
                .build();

            autorRepository.save(revisor);
            System.out.println("Usuario revisor creado: revisor@editorial.com / revisor123");
        }

        // Usuario Autor por defecto
        if (!autorRepository.existsByEmail("autor@editorial.com")) {
            Rol autorRole = rolRepository.findByNombre("ROLE_AUTOR")
                .orElseThrow(() -> new RuntimeException("Rol AUTOR no encontrado"));

            Autor autor = Autor.builder()
                .nombres("Juan")
                .apellidos("Pérez")
                .email("autor@editorial.com")
                .password(passwordEncoder.encode("autor123"))
                .afiliacion("Instituto de Investigación")
                .orcid("0000-0000-0000-0000")
                .biografia("Investigador en ciencias computacionales")
                .roles(Set.of(autorRole))
                .activo(true)
                .build();

            autorRepository.save(autor);
            System.out.println("Usuario autor creado: autor@editorial.com / autor123");
        }
    }
}

