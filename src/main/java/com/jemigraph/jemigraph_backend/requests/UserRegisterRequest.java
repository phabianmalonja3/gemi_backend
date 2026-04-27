package com.jemigraph.jemigraph_backend.requests;

import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data

@RequiredArgsConstructor
public class UserRegisterRequest {
    private String email;
    private String password;
    private String phoneNumber;
    private String name;
}
