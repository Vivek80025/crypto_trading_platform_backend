package com.vivek.Treading_Backend.request;

import lombok.Data;

@Data
public class AuthRequest {
    private String email;
    private String fullName;
    private String password;
}
