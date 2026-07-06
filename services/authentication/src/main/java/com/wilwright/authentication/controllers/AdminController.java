package com.wilwright.authentication.controllers;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.wilwright.authentication.http.Routes;

import lombok.AllArgsConstructor;

@RestController
@RequestMapping(Routes.Auth.ADMIN)
@AllArgsConstructor
public class AdminController {
    
}
