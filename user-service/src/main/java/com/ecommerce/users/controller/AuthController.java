package com.ecommerce.users.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.users.dto.AuthRequest;
import com.ecommerce.users.dto.TokenResponse;
import com.ecommerce.users.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/token")
    public TokenResponse token(@Valid @RequestBody AuthRequest request) {
        return userService.authenticate(request);
    }
}
