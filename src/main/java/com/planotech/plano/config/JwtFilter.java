package com.planotech.plano.config;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Service;
import org.springframework.web.filter.OncePerRequestFilter;

import com.planotech.plano.service.JwtService;
import com.planotech.plano.service.MyUserDetailService;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Service
public class JwtFilter extends OncePerRequestFilter {

    @Autowired
    JwtService jwtService;

    @Autowired
    ApplicationContext context;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException{

        try {
            String authToken = request.getHeader("Authorization");
            String token = null;
            String username = null;
            if (authToken != null && authToken.startsWith("Bearer")) {
                token = authToken.substring(7);
                username = jwtService.extractUsername(token);
            }
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = context.getBean(MyUserDetailService.class).loadUserByUsername(username);
                if (jwtService.validateToken(token, userDetails)) {
                    UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authenticationToken);
                }
            }
            filterChain.doFilter(request, response);
        } catch (ExpiredJwtException ex) {
            sendErrorResponse(response,
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "JWT token has expired");
            return;
        } catch (JwtException | IllegalArgumentException ex) {
            sendErrorResponse(response,
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Invalid JWT token");
            return;
        }

    }

    private void sendErrorResponse(HttpServletResponse response,
                                   int status,
                                   String message) throws IOException {

        response.setStatus(status);
        response.setContentType("application/json");

        response.getWriter().write("""
                    {
                      "status": "fail",
                      "code": %d,
                      "message": "%s"
                    }
                """.formatted(status, message));
    }
}