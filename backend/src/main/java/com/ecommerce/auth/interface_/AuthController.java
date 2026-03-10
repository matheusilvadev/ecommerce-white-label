package com.ecommerce.auth.interface_;

import com.ecommerce.auth.application.command.LoginCommand;
import com.ecommerce.auth.application.command.RefreshTokenCommand;
import com.ecommerce.auth.application.command.RegisterCommand;
import com.ecommerce.auth.application.dto.TokenResult;
import com.ecommerce.auth.application.usecase.LoginUseCase;
import com.ecommerce.auth.application.usecase.LogoutUseCase;
import com.ecommerce.auth.application.usecase.RefreshTokenUseCase;
import com.ecommerce.auth.application.usecase.RegisterUseCase;
import com.ecommerce.auth.interface_.dto.AuthResponse;
import com.ecommerce.auth.interface_.dto.LoginRequest;
import com.ecommerce.auth.interface_.dto.RegisterRequest;
import com.ecommerce.shared.dto.ApiResponse;
import com.ecommerce.shared.exception.BusinessException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private static final Duration COOKIE_MAX_AGE = Duration.ofDays(7);
    private static final String   COOKIE_NAME    = "refreshToken";

    private final RegisterUseCase     registerUseCase;
    private final LoginUseCase        loginUseCase;
    private final RefreshTokenUseCase refreshTokenUseCase;
    private final LogoutUseCase       logoutUseCase;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request) {

        TokenResult result = registerUseCase.execute(
            new RegisterCommand(request.email(), request.password()));

        return ResponseEntity.status(HttpStatus.CREATED)
            .header(HttpHeaders.SET_COOKIE, buildRefreshCookie(result.refreshToken()).toString())
            .body(ApiResponse.success(new AuthResponse(result.accessToken())));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        TokenResult result = loginUseCase.execute(
            new LoginCommand(request.email(), request.password()));

        return ResponseEntity.ok()
            .header(HttpHeaders.SET_COOKIE, buildRefreshCookie(result.refreshToken()).toString())
            .body(ApiResponse.success(new AuthResponse(result.accessToken())));
    }

    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<AuthResponse>> refresh(
            @CookieValue(name = COOKIE_NAME, required = false) String refreshToken) {

        if (refreshToken == null) {
            throw new BusinessException("MISSING_REFRESH_TOKEN",
                "Refresh token ausente", HttpStatus.UNAUTHORIZED);
        }

        TokenResult result = refreshTokenUseCase.execute(new RefreshTokenCommand(refreshToken));

        return ResponseEntity.ok()
            .header(HttpHeaders.SET_COOKIE, buildRefreshCookie(result.refreshToken()).toString())
            .body(ApiResponse.success(new AuthResponse(result.accessToken())));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = COOKIE_NAME, required = false) String refreshToken) {

        if (refreshToken != null) {
            logoutUseCase.execute(refreshToken);
        }

        return ResponseEntity.noContent()
            .header(HttpHeaders.SET_COOKIE, clearRefreshCookie().toString())
            .build();
    }

    // ── Cookie helpers ────────────────────────────────────────────────────────

    private ResponseCookie buildRefreshCookie(String token) {
        return ResponseCookie.from(COOKIE_NAME, token)
            .httpOnly(true)
            .secure(true)
            .sameSite("Strict")
            .path("/auth")
            .maxAge(COOKIE_MAX_AGE)
            .build();
    }

    private ResponseCookie clearRefreshCookie() {
        return ResponseCookie.from(COOKIE_NAME, "")
            .httpOnly(true)
            .secure(true)
            .sameSite("Strict")
            .path("/auth")
            .maxAge(0)
            .build();
    }
}
