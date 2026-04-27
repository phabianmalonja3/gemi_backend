package com.jemigraph.jemigraph_backend.services;

import com.jemigraph.jemigraph_backend.DTO.LocationUpdateRequest; // Hakikisha una DTO ya lat/lon
import com.jemigraph.jemigraph_backend.repository.UserRepository;
import lombok.AllArgsConstructor;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@AllArgsConstructor
public class PhotographerService {

    private final UserRepository userRepository;
    private final RedisTemplate<String, Object> redisTemplate;

    // Hii ndiyo "Radar" yetu ya Redis
    private static final String REDIS_GEO_KEY = "ACTIVE_PHOTOGRAPHERS";

    @Transactional
    public Map<String, Object> updateLiveStatus(String email, LocationUpdateRequest request) {
        var user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // 1. Update Database Status
        user.setIsOnline(request.isOnline());
        if (!request.isOnline()) {
            user.setIsBusy(false);
        }

        // Hifadhi pia coordinates kwenye DB kwa ajili ya history
//        user.setLatitude(request.getLatitude());
//        user.setLongitude(request.getLongitude());
//        userRepository.save(user);

        // 2. Redis Operations (The Bolt Way)
        if (request.isOnline()) {
            // Ongeza mpiga picha kwenye Redis Geo Index
            // Redis inachukua: Key, Point(longitude, latitude), Member(email)
            redisTemplate.opsForGeo().add(
                    REDIS_GEO_KEY,
                    new Point(request.getLongitude(), request.getLatitude()),
                    email
            );
        } else {
            // Akizima Online, mtoe kwenye Redis kabisa asionekane kwenye Radar
            redisTemplate.opsForZSet().remove(REDIS_GEO_KEY, email);
        }

        Map<String, Object> response = new HashMap<>();
        response.put("email", email);
        response.put("isOnline", user.getIsOnline());
        response.put("status", request.isOnline() ? "LIVE" : "OFFLINE");
        response.put("message", request.isOnline() ?
                "You are now LIVE. Clients nearby can see you!" :
                "You are now OFFLINE.");

        return response;
    }
}