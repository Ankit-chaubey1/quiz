package com.quizapp.dto;

import lombok.Data;

@Data
public class SignupRequest {
    private String username;
    private String password;
    private String fullName;
    private String role; // Option dena hai ya nahi, ye aapke upar hai
}
