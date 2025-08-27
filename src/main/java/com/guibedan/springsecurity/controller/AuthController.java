package com.guibedan.springsecurity.controller;

import com.guibedan.springsecurity.controller.dto.CreateUser;
import com.guibedan.springsecurity.controller.dto.LoginRequest;
import com.guibedan.springsecurity.controller.dto.LoginResponse;
import com.guibedan.springsecurity.service.AuthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest loginRequest) {
        var response = authService.login(loginRequest);
        return ResponseEntity.ok(response);
    }

    @PostMapping("register")
    public ResponseEntity<Void> newUser(@RequestBody CreateUser user) {
        authService.newUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

}
