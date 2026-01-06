package com.vivek.Treading_Backend.controller;
import com.vivek.Treading_Backend.request.AuthRequest;
import com.vivek.Treading_Backend.response.AuthResponse;
import com.vivek.Treading_Backend.service.AuthService;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    //constructor injection
    private final AuthService authService;

    /*
    not write this for all field use lombok,
    constructor injection<--recommended,(allows easier unit testing, and avoids hidden null issues.)
    @Autowired<--field injection(works, but less preferred)
    public AuthController(AuthService authService) {
        this.authService = authService;
    }
     */

    @PostMapping("/signup")
    public ResponseEntity<String> register(@RequestBody AuthRequest request) throws Exception {
        return authService.register(request);
    }

    @PostMapping("/signing")
    public ResponseEntity<String> login(@RequestBody AuthRequest request) throws Exception {
        return authService.login(request);
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<AuthResponse> verifyOtp(
            @RequestParam String otp,
            @RequestParam String email
    ) throws Exception {
        return authService.verifyOtp(otp, email);
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<String> forgotPassword(@RequestParam String email) throws MessagingException {
        return authService.forgotPassword(email);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<String> resetPassword(@RequestParam String email,
                                                @RequestParam String otp,
                                                @RequestParam String newPassword) throws Exception {
       return authService.resetPassword(email,otp,newPassword);
    }

    @PostMapping("/resend-otp")
    public ResponseEntity<String> sendOtp(@RequestParam String email) throws MessagingException {
        authService.sentLoginSignupOtp(email);
        return ResponseEntity.ok("resend otp on--"+email);
    }
}
