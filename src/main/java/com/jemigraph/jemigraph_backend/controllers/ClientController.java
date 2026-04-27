package com.jemigraph.jemigraph_backend.controllers;

import com.jemigraph.jemigraph_backend.DTO.NearbyPhotographerResponse;
import com.jemigraph.jemigraph_backend.services.ClientService;
import com.jemigraph.jemigraph_backend.services.RateLimiterService; // Huduma ya ulinzi
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/client")
@RequiredArgsConstructor
public class ClientController {

    private final ClientService clientService;
    private final RateLimiterService rateLimiterService;

    @GetMapping("/nearby")
    public ResponseEntity<?> getNearbyPhotographers(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam(defaultValue = "10.0") double radius, // Tumeongeza radius hadi 10km
            HttpServletRequest request
    ) {
        // 1. Rate Limiting Check (Ulinzi wa Redis)
        String clientIp = request.getRemoteAddr();
        if (!rateLimiterService.isAllowed(clientIp)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(Map.of("message", "Too many requests. Tulia kidogo (1 min)."));
        }

        // 2. Return nearby photographers with calculated data
        List<NearbyPhotographerResponse> photographers = clientService.findNearby(lat, lon, radius);
        return ResponseEntity.ok(photographers);
    }
}