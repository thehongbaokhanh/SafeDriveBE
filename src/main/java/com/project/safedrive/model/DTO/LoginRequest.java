package com.project.safedrive.model.DTO;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {
    private String email; // email hoặc username
    private String password;
}

