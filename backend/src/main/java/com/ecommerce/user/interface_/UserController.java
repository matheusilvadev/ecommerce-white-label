package com.ecommerce.user.interface_;

import com.ecommerce.shared.dto.ApiResponse;
import com.ecommerce.shared.dto.PageResponse;
import com.ecommerce.user.application.command.UpdateUserProfileCommand;
import com.ecommerce.user.application.usecase.GetUserProfileUseCase;
import com.ecommerce.user.application.usecase.ListUsersUseCase;
import com.ecommerce.user.application.usecase.ResendVerificationEmailUseCase;
import com.ecommerce.user.application.usecase.UpdateUserProfileUseCase;
import com.ecommerce.user.application.usecase.VerifyEmailUseCase;
import com.ecommerce.user.interface_.dto.UpdateUserProfileRequest;
import com.ecommerce.user.interface_.dto.UserProfileResponse;
import com.ecommerce.user.interface_.dto.UserSummaryResponse;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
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
    private final ListUsersUseCase               listUsersUseCase;

    @GetMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<UserProfileResponse>> getMe(
            @AuthenticationPrincipal UUID userId,
            Authentication authentication) {
        var user = getProfileUseCase.execute(userId);
        String role = authentication.getAuthorities().stream()
            .map(a -> a.getAuthority().replace("ROLE_", ""))
            .findFirst()
            .orElse("BUYER");
        return ResponseEntity.ok(ApiResponse.success(UserProfileResponse.from(user, role)));
    }

    @PutMapping("/me")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateMe(
            @AuthenticationPrincipal UUID userId,
            Authentication authentication,
            @Valid @RequestBody UpdateUserProfileRequest request) {
        var command = new UpdateUserProfileCommand(userId, request.name(), request.phone());
        var user = updateProfileUseCase.execute(command);
        String role = authentication.getAuthorities().stream()
            .map(a -> a.getAuthority().replace("ROLE_", ""))
            .findFirst()
            .orElse("BUYER");
        return ResponseEntity.ok(ApiResponse.success(UserProfileResponse.from(user, role)));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PageResponse<UserSummaryResponse>> listUsers(
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size) {
        var pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        var result = listUsersUseCase.execute(pageable);
        return ResponseEntity.ok(PageResponse.from(result.map(UserSummaryResponse::from)));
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
