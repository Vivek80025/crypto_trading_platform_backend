package com.vivek.Treading_Backend.service.impl;

import com.vivek.Treading_Backend.config.JwtProvider;
import com.vivek.Treading_Backend.model.User;
import com.vivek.Treading_Backend.model.VerificationCode;
import com.vivek.Treading_Backend.repository.UserRepository;
import com.vivek.Treading_Backend.repository.VerificationCodeRepository;
import com.vivek.Treading_Backend.request.AuthRequest;
import com.vivek.Treading_Backend.response.AuthResponse;
import com.vivek.Treading_Backend.service.AuthService;
import com.vivek.Treading_Backend.service.CustomUserDetailsService;
import com.vivek.Treading_Backend.service.EmailService;
import com.vivek.Treading_Backend.utils.OtpUtils;
import jakarta.mail.MessagingException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CustomUserDetailsService userDetailsService;
    private final VerificationCodeRepository verificationCodeRepository;
    private final EmailService emailService;

    @Override
    public ResponseEntity<String> register(AuthRequest req) throws Exception {
        String email = req.getEmail();
        User isEmailExist = userRepository.findByEmail(email);
        if(isEmailExist!=null){
            throw new Exception("Email is already exist...");
        }
        User newUser = new User();
        newUser.setEmail(req.getEmail());
        newUser.setFullName(req.getFullName());
        newUser.setPassword(passwordEncoder.encode(req.getPassword()));
        userRepository.save(newUser);
        sentLoginSignupOtp(req.getEmail());
        return ResponseEntity.ok(email);
    }

    @Override
    public ResponseEntity<String> login(AuthRequest req) throws MessagingException {
        String email = req.getEmail();
        String password = req.getPassword();
        User authUser = userRepository.findByEmail(email);

        if(authUser==null) throw new BadCredentialsException("user not found with this email...");
        if (!passwordEncoder.matches(password, authUser.getPassword())) {
            throw new BadCredentialsException("Invalid password!");
        }
        sentLoginSignupOtp(email);

        return ResponseEntity.ok(email);
    }

    @Override
    public void sentLoginSignupOtp(String email) throws MessagingException {
        VerificationCode isExistVerification = verificationCodeRepository.findByEmail(email);

        if (isExistVerification != null) {
            verificationCodeRepository.delete(isExistVerification);
        }
        String otp = OtpUtils.generateOtp();
        VerificationCode verificationCode = new VerificationCode();
        verificationCode.setOtp(otp);
        verificationCode.setEmail(email);
        verificationCodeRepository.save(verificationCode);

        emailService.sendVerificationOtpEmail(email,otp);
    }

    @Override
    public ResponseEntity<AuthResponse> verifyOtp(String otp, String email) throws Exception {
        VerificationCode vc = verificationCodeRepository.findByEmail(email);
        if (vc == null || !vc.getOtp().equals(otp)) {
            throw new Exception("Invalid OTP!");
        }

        verificationCodeRepository.delete(vc);

        UserDetails userDetails = userDetailsService.loadUserByUsername(email);
        Authentication auth = new UsernamePasswordAuthenticationToken(userDetails.getUsername(),null,userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(auth);
        String jwt = JwtProvider.generateToken(auth);
        AuthResponse res = new AuthResponse();
        res.setJwt(jwt);
        res.setMsg("verify otp successfully...");
        return ResponseEntity.ok(res);
    }

    @Override
    public ResponseEntity<String> forgotPassword(String email) throws MessagingException {
        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new BadCredentialsException("User not found with this email...");
        }

        // Reuse your OTP method
        sentLoginSignupOtp(email);

        return ResponseEntity.ok(email);
    }

    @Override
    public ResponseEntity<String> resetPassword(String email, String otp, String newPassword) throws Exception {
        VerificationCode vc = verificationCodeRepository.findByEmail(email);

        if (vc == null || !vc.getOtp().equals(otp)) {
            throw new Exception("Invalid OTP!");
        }

        User user = userRepository.findByEmail(email);
        if (user == null) {
            throw new Exception("User not found!");
        }

        // Update password
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        // Remove verification code as it is no longer needed
        verificationCodeRepository.delete(vc);

        return ResponseEntity.ok("Password reset successfully");
    }
}
