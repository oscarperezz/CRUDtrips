//· Notes --> 
// This file represents the entry point where any client can sign uo for a new
// account of authenticate to obtain an access token.

//· Responsibility --> 
//· To incercept incoming web requests, verify basic input validity, forward 
//· the playload to the business logic layer and return the corresponding HTTP 
//· status code and formatted response body.

package com.mytrips.controller;

import com.mytrips.dto.AuthResponse;
import com.mytrips.dto.LoginRequest;
import com.mytrips.dto.RegisterRequest;
import com.mytrips.dto.RegisterResponse;
import com.mytrips.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController                 // Spring REST controller.
@RequestMapping("/api/auth")    // Base path for all authentication operations.

public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<RegisterResponse> register(@Valid @RequestBody RegisterRequest request) {
        RegisterResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
