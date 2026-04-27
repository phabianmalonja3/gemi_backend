package com.jemigraph.jemigraph_backend.responses;

import com.jemigraph.jemigraph_backend.Entities.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@AllArgsConstructor

@Data

public class AuthentificationResponse {
    private String token;

}
