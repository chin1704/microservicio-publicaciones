package com.microservice.auth.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.microservice.auth.entity.Autor;
import com.microservice.auth.entity.Rol;
import com.microservice.auth.persistence.AutorRepository;
import com.microservice.auth.persistence.RolRepository;
import com.microservice.auth.dto.RegisterRequest;

import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AutorServiceImpl implements IAutorService, UserDetailsService {

    @Autowired
    private AutorRepository autorRepository;

    @Autowired
    private RolRepository rolRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Autor autor = autorRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + username));

        Collection<SimpleGrantedAuthority> authorities = autor.getRoles()
                .stream()
                .map(rol -> new SimpleGrantedAuthority(rol.getNombre()))
                .collect(Collectors.toList());

        return User.builder()
                .username(autor.getEmail())
                .password(autor.getPassword())
                .authorities(authorities)
                .accountExpired(false)
                .accountLocked(!autor.getActivo())
                .credentialsExpired(false)
                .disabled(!autor.getActivo())
                .build();
    }

    @Override
    public List<Autor> findAll() {
        return (List<Autor>) autorRepository.findAll();
    }

    @Override
    public Autor findById(UUID id) {
        return autorRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Autor no encontrado"));
    }

    @Override
    public Autor findByEmail(String email) {
        return autorRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Autor no encontrado"));
    }

    @Override
    public void save(Autor autor) {
        if (autor.getPassword() != null) {
            autor.setPassword(passwordEncoder.encode(autor.getPassword()));
        }
        autorRepository.save(autor);
    }

    @Override
    public void delete(UUID id) {
        autorRepository.deleteById(id);
    }

    @Override
    @Transactional
    public Autor registerAutor(RegisterRequest request) {
        if (autorRepository.existsByEmail(request.getEmail())) {
            throw new RuntimeException("El email ya está registrado");
        }

        // Asignar rol por defecto según el tipo
        Rol rolDefault = rolRepository.findByNombre("ROLE_AUTOR")
                .orElseThrow(() -> new RuntimeException("Rol por defecto no encontrado"));

        Autor autor = Autor.builder()
                .nombres(request.getNombres())
                .apellidos(request.getApellidos())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .afiliacion(request.getAfiliacion())
                .orcid(request.getOrcid())
                .biografia(request.getBiografia())
                .fotoUrl(request.getFotoUrl())
                .roles(Set.of(rolDefault))
                .activo(true)
                .build();

        return autorRepository.save(autor);
    }

    @Override
    public Autor findByUsername(String username) {
        throw new UnsupportedOperationException("Unimplemented method 'findByUsername'");
    }

    @Override
    public boolean existsByUsername(String username) {
        throw new UnsupportedOperationException("Unimplemented method 'existsByUsername'");
    }

    @Override
    public boolean existsByEmail(String email) {
        return autorRepository.existsByEmail(email);
    }
}