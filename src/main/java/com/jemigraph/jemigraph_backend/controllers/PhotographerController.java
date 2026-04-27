package com.jemigraph.jemigraph_backend.controllers;

import com.jemigraph.jemigraph_backend.DTO.LocationUpdateRequest;
import com.jemigraph.jemigraph_backend.services.PhotographerService;
import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.Map;

@RestController
@RequestMapping("/photographer")
@AllArgsConstructor
public class PhotographerController {

    private final PhotographerService service;

    @PatchMapping("/status/toggle")
    public ResponseEntity<Map<String, Object>> toggleLiveStatus(
            @RequestBody LocationUpdateRequest request,
            Principal principal
    ) {
        return ResponseEntity.ok(service.updateLiveStatus(principal.getName(), request));
    }
}
