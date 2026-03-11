package com.ecommerce.user.interface_;

import com.ecommerce.shared.dto.ApiResponse;
import com.ecommerce.user.application.command.UpdateUserProfileCommand;
import com.ecommerce.user.application.usecase.GetUserProfileUseCase;
import com.ecommerce.user.application.usecase.ResendVerificationEmailUseCase;
import com.ecommerce.user.application.usecase.UpdateUserProfileUseCase;
import com.ecommerce.user.application.usecase.VerifyEmailUseCase;
import com.ecommerce.user.interface_.dto.UpdateUserProfileRequest;
import com.ecommerce.user.interface_.dto.UserProfileResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Validated
public class UserController {

    private final GetUserProfileUseCase          getProfileUseCase;
    private final UpdateUserProfileUseCase       updateProfileUseCase;
    private final VerifyEmailUseCase             verifyEmailUseCase;
    private final ResendVerificationEmailUseCase resendVerificationEmailUseCase;

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getMe(
            @AuthenticationPrincipal UUID userId) {
        var user = getProfileUseCase.execute(userId);
        return ResponseEntity.ok(ApiResponse.success(UserProfileResponse.from(user)));
    }

    @PutMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateMe(
            @AuthenticationPrincipal UUID userId,
            @Valid @RequestBody UpdateUserProfileRequest request) {
        var command = new UpdateUserProfileCommand(userId, request.name(), request.phone());
        var user = updateProfileUseCase.execute(command);
        return ResponseEntity.ok(ApiResponse.success(UserProfileResponse.from(user)));
    }

    @GetMapping("/verify-email")
    public ResponseEntity<ApiResponse<Void>> verifyEmail(
            @RequestParam @NotBlank String token) {
        verifyEmailUseCase.execute(token);
        return ResponseEntity.ok(ApiResponse.ok("E-mail verificado com sucesso"));
    }

    @PostMapping("/me/resend-verification")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<Void>> resendVerification(
            @AuthenticationPrincipal UUID userId) {
        resendVerificationEmailUseCase.execute(userId);
        return ResponseEntity.ok(ApiResponse.ok("E-mail de verificação reenviado"));
    }
}
