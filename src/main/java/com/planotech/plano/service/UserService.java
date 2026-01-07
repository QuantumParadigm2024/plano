package com.planotech.plano.service;

import java.util.HashMap;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.planotech.plano.dto.User;
import com.planotech.plano.repository.UserRepository;

@Service
public class UserService {

    @Autowired
    UserRepository userRepo;

    @Autowired
    AuthenticationManager authenticationManager;

    @Autowired
    JwtService jwtService;

    @Autowired
    PasswordEncoder passwordEncoder;

    public ResponseEntity<?> login(String email, String password) {
        HashMap<String, Object> response = new HashMap<>();
        try {
            Authentication authenticate = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));
            if (authenticate.isAuthenticated()) {
                User user = userRepo.findByEmail(email);
                String jwtToken = jwtService.generateToken(user);
                String refreshToken = jwtService.generateRefreshToken(user);
                user.setRefreshToken(refreshToken);
                userRepo.save(user);

                response.put("message", "login successful");
                response.put("code", 200);
                response.put("status", "success");
                response.put("token", jwtToken);
                response.put("refreshToken", refreshToken);
                return ResponseEntity.ok(response);
            }
        } catch (AuthenticationException e) {
            response.put("message", "Invalid username or password");
            response.put("code", HttpStatus.UNAUTHORIZED.value());
            response.put("status", "fail");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
        }
        response.put("message", "Invalid username or password");
        response.put("code", HttpStatus.BAD_REQUEST.value());
        response.put("status", "fail");
        return ResponseEntity.badRequest().body(response);
    }

    public ResponseEntity<?> register(User user) {
        HashMap<String, Object> response = new HashMap<>();
        User exEmployee = userRepo.findByEmail(user.getEmail());
        if (exEmployee != null) {
            response.put("message", "employees present with this email id");
            response.put("code", HttpStatus.BAD_REQUEST.value());
            response.put("status", "fail");
            return ResponseEntity.badRequest().body(response);
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        User employee = userRepo.save(user);
        response.put("message", "saved successfully");
        response.put("code", HttpStatus.OK.value());
        response.put("status", "success");
        response.put("data", employee);
        return ResponseEntity.ok(response);
    }
}

