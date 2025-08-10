package com.microservice.auth.service;


import java.util.List;

import com.microservice.auth.entity.Rol;

public interface IRolService {

    List<Rol> findAll();
}