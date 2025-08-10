package com.microservice.auth.persistence;

import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import com.microservice.auth.entity.Rol;
import java.util.Optional;

@Repository
public interface RolRepository extends CrudRepository<Rol, Long> {
    Optional<Rol> findByNombre(String nombre);
    boolean existsByNombre(String nombre);
}