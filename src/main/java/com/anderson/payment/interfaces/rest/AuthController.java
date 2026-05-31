package com.anderson.payment.interfaces.rest;

import com.anderson.payment.infrastructure.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final JwtTokenProvider jwtTokenProvider;

    @PostMapping("/token")
    public ResponseEntity<Map<String, String>> generateToken(@RequestParam String username) {
        // For demo only: generate a token without real authentication
        String token = jwtTokenProvider.createToken(username);
        return ResponseEntity.ok(Map.of("token", token));
    }
}
