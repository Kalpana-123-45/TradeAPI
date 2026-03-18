package com.tradeapi.controller;

import com.tradeapi.model.TokenResponse;
import com.tradeapi.util.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Token management")
public class AuthController {

    private final JwtUtil jwtUtil;

    @PostMapping("/token")
    @Operation(
        summary = "Issue a guest JWT",
        description = "Returns a time-limited JWT. Use it as: `Authorization: Bearer <token>`"
    )
    public TokenResponse issueGuestToken() {
        String token = jwtUtil.generateToken("guest", "guest");
        return TokenResponse.builder()
                .accessToken(token)
                .expiresInHours(jwtUtil.getExpirationHours())
                .build();
    }
}
