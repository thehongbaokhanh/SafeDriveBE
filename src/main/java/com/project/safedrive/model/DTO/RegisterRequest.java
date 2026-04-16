package com.project.safedrive.model.DTO;

import lombok.*;

@Getter
@Setter
public class RegisterRequest {
    private String username;
    private String password;
    private String fullName;
    private String phone;
    private String email;
    private String address;
}