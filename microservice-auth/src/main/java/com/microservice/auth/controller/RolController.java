package com.microservice.auth.controller;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.microservice.auth.entity.Rol;
import com.microservice.auth.service.IRolService;

import java.util.List;

@RestController
@RequestMapping("/api/roles")
public class RolController {

    @Autowired
    private IRolService rolService;

    @GetMapping("/all")
    public ResponseEntity<List<Rol>> findAllRoles() {
        return ResponseEntity.ok(rolService.findAll());
    }
}