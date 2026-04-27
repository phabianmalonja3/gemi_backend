package com.jemigraph.jemigraph_backend.controllers;


import com.jemigraph.jemigraph_backend.requests.AuthenticationRequest;

import com.jemigraph.jemigraph_backend.requests.UserRegisterRequest;
import com.jemigraph.jemigraph_backend.services.AuthentificationService;
import lombok.AllArgsConstructor;
import lombok.NonNull;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("auth")
@AllArgsConstructor
public class AuthentificationController {
    
    private final AuthentificationService authentificationService;

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> authenticate(
            @NonNull
            @RequestBody AuthenticationRequest request
    ) {

        return ResponseEntity.ok( authentificationService.login(request));
    }
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(
            @NonNull
            @RequestBody UserRegisterRequest request
    ) {

        return ResponseEntity.ok( authentificationService.register(request));
    }



    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<String> handleBadCredentials(BadCredentialsException ex) {
        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body("Incorrect Email or Password Try Again");
    }
}
