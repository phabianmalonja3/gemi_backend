package com.jemigraph.jemigraph_backend.services;


import com.jemigraph.jemigraph_backend.Entities.User;
import com.jemigraph.jemigraph_backend.enums.UserRole;
import com.jemigraph.jemigraph_backend.exceptions.UserAlreadyExistsException;
import com.jemigraph.jemigraph_backend.repository.UserRepository;
import com.jemigraph.jemigraph_backend.requests.AuthenticationRequest;
import com.jemigraph.jemigraph_backend.requests.LoginRequest;
import com.jemigraph.jemigraph_backend.requests.UserRegisterRequest;
import com.jemigraph.jemigraph_backend.responses.AuthentificationResponse;
import com.jemigraph.jemigraph_backend.responses.UserResponse;
import lombok.AllArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@AllArgsConstructor
public class AuthentificationService {

    private  final UserRepository userRepository;
    private  final JwtService jwtService;
    private  final PasswordEncoder passwordEncoder;

    private final AuthenticationManager authenticationManager;

    public Map<String,Object> login(AuthenticationRequest request){

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.email(),
                        request.password()
                )
        );
        var jwtToken = jwtService.generateToken(request.email());

        var user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Map<String, Object> response = new HashMap<>();
        response.put("token", jwtToken);
        response.put("user", UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .build());

        return response;

    }

    public Map<String, Object> register(UserRegisterRequest request) {

        // 1. Kagua kama email ipo tayari
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException("Email Already Exist In Our System .");
        }

        // 2. Kama haipo, endelea na usajili
        var createdUser = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(UserRole.PHOTOGRAPHER)
                .isBusy(false)
                .isOnline(false)
                .build();

        var savedUser = userRepository.save(createdUser);

        var jwtToken = jwtService.generateToken(savedUser.getEmail());

        Map<String, Object> regResponse = new HashMap<>();
        regResponse.put("token", jwtToken);
        regResponse.put("user", UserResponse.builder()
                .name(savedUser.getName())
                .email(savedUser.getEmail())
                .role(savedUser.getRole().name())
                .build());

        return regResponse;
    }
}
