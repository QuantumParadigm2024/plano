package com.planotech.plano.controller;

import java.util.HashMap;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.planotech.plano.dto.User;
import com.planotech.plano.repository.UserRepository;
import com.planotech.plano.response.ResponseHelper;
import com.planotech.plano.service.JwtService;
import com.planotech.plano.service.UserPrincipal;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;

@RestController
@RequestMapping("/user")
public class AuthController {

    @Autowired
    JwtService jwtService;

    @Autowired
    UserRepository userRepo;

    @Autowired
    ResponseHelper responseHelper;

    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(@RequestBody Map<String, String> request) {
        String refreshToken = request.get("refreshToken");
        if (refreshToken == null) {
            return responseHelper.error(HttpStatus.BAD_REQUEST, "Refresh token required");
        }
        try {
            String email = jwtService.extractUsername(refreshToken);
            User user = userRepo.findByEmail(email);
            if (user == null || !refreshToken.equals(user.getRefreshToken())) {
                return responseHelper.error(HttpStatus.UNAUTHORIZED, "Invalid refresh token");
            }
            if (!jwtService.validateToken(refreshToken, new UserPrincipal(user))) {
                return responseHelper.error(HttpStatus.UNAUTHORIZED, "Refresh token expired");
            }
            String newAccessToken = jwtService.generateToken(user);
            String newRefreshToken = jwtService.generateRefreshToken(user);
            user.setRefreshToken(newRefreshToken);
            userRepo.save(user);

            Map<String, String> tokens = new HashMap<>();
            tokens.put("accessToken", newAccessToken);
            tokens.put("refreshToken", newRefreshToken);
            return ResponseEntity.ok(tokens);
        } catch (ExpiredJwtException ex) {
            return responseHelper.error(HttpStatus.UNAUTHORIZED, "Refresh token expired");
        } catch (JwtException | IllegalArgumentException ex) {
            return responseHelper.error(HttpStatus.UNAUTHORIZED, "Invalid refresh token");
        }
    }
}
