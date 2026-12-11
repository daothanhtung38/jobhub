package com.jubhub.controller;

import com.jubhub.common.ApiResponse;
import com.jubhub.exception.DuplicateResourceException;
import com.jubhub.model.dto.request.LoginRequest;
import com.jubhub.model.dto.request.RefreshTokenRequest;
import com.jubhub.model.dto.request.RegisterRequest;
import com.jubhub.model.dto.request.RecruiterEmailOtpRequest;
import com.jubhub.model.dto.response.AuthResponse;
import com.jubhub.service.interfaces.AuthService;
import com.jubhub.service.implement.RecruiterEmailVerificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Authentication", description = "Các API xác thực và phân quyền")
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final RecruiterEmailVerificationService emailVerificationService;

    @Operation(summary = "Đăng ký tài khoản mới", description = "Đăng ký tài khoản với vai trò ROLE_CANDIDATE (mặc định) hoặc ROLE_RECRUITER")
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        ApiResponse<AuthResponse> body = response.getAccessToken() == null
                ? ApiResponse.<AuthResponse>builder().status(HttpStatus.CREATED.value())
                        .message("Đăng ký thành công. Vui lòng xác minh email bằng OTP").data(response).build()
                : ApiResponse.success("Đăng ký tài khoản thành công", response);
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @PostMapping("/recruiters/email-otp")
    public ApiResponse<Void> resendRecruiterOtp(@Valid @RequestBody LoginRequest request) {
        emailVerificationService.resend(request);
        return ApiResponse.success("Đã gửi mã OTP mới", null);
    }

    @PostMapping("/recruiters/verify-email")
    public ApiResponse<Void> verifyRecruiterEmail(@Valid @RequestBody RecruiterEmailOtpRequest request) {
        if (!emailVerificationService.verify(request)) {
            throw new DuplicateResourceException("OTP không hợp lệ, đã hết hạn hoặc đã vượt số lần thử",
                    HttpStatus.BAD_REQUEST);
        }
        return ApiResponse.success("Đã xác minh email. Bạn có thể đăng nhập", null);
    }

    @Operation(summary = "Đăng nhập", description = "Đăng nhập hệ thống bằng email và mật khẩu")
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Đăng nhập thành công", response));
    }

    @Operation(summary = "Làm mới Access Token bằng Refresh Token")
    @PostMapping("/refreshToken")
    public ResponseEntity<AuthResponse> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        AuthResponse response = authService.refreshToken(request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "Đăng xuất tài khoản (Thu hồi Refresh Token)")
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@Valid @RequestBody RefreshTokenRequest request) {
        authService.logout(request.getRefreshToken());
        return ResponseEntity.noContent().build();
    }
}
