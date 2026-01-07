package com.planotech.plano.response;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

@Service
public class ResponseHelper {

    public ResponseEntity<?> error(
            HttpStatus status, String message) {

        Map<String, Object> response = new HashMap<String, Object>();
        response.put("status", "fail");
        response.put("code", status.value());
        response.put("message", message);

        return org.springframework.http.ResponseEntity.status(status).body(response);
    }
}
