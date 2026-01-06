package com.vivek.Treading_Backend.service;

import com.vivek.Treading_Backend.model.User;
import com.vivek.Treading_Backend.request.AuthRequest;
import com.vivek.Treading_Backend.response.AuthResponse;
import jakarta.mail.MessagingException;
import org.springframework.http.ResponseEntity;

public interface AuthService {
    public ResponseEntity<String> register(AuthRequest req) throws Exception;
    public ResponseEntity<String> login(AuthRequest req) throws MessagingException;
    public void sentLoginSignupOtp(String email) throws MessagingException;
    public ResponseEntity<AuthResponse> verifyOtp(String otp, String email) throws Exception;
    public ResponseEntity<String> forgotPassword(String email) throws MessagingException;
    public ResponseEntity<String> resetPassword(String email, String otp, String newPassword) throws Exception;
}
