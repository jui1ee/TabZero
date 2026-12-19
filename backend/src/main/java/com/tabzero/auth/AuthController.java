package com.tabzero.auth;

import com.tabzero.auth.dto.AuthResponse;
import com.tabzero.auth.dto.LoginRequest;
import com.tabzero.auth.dto.RegisterRequest;
import com.tabzero.common.security.SecurityUtils;
import com.tabzero.user.UserResponse;
import com.tabzero.user.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;
    private final UserService userService;
    private final RefreshCookieFactory refreshCookieFactory;

    public AuthController(
            AuthService authService,
            UserService userService,
            RefreshCookieFactory refreshCookieFactory) {
        this.authService = authService;
        this.userService = userService;
        this.refreshCookieFactory = refreshCookieFactory;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request, HttpServletRequest http) {
        AuthResult result = authService.register(request, http.getHeader(HttpHeaders.USER_AGENT));
        return respond(result, HttpStatus.CREATED);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request, HttpServletRequest http) {
        AuthResult result = authService.login(request, http.getHeader(HttpHeaders.USER_AGENT));
        return respond(result, HttpStatus.OK);
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
            @CookieValue(name = RefreshCookieFactory.COOKIE_NAME, required = false) String refreshToken,
            HttpServletRequest http) {
        AuthResult result = authService.refresh(refreshToken, http.getHeader(HttpHeaders.USER_AGENT));
        return respond(result, HttpStatus.OK);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @CookieValue(name = RefreshCookieFactory.COOKIE_NAME, required = false) String refreshToken) {
        authService.logout(refreshToken);
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, refreshCookieFactory.clear().toString())
                .build();
    }

    @GetMapping("/me")
    public UserResponse me() {
        return userService.getProfile(SecurityUtils.currentUserId());
    }

    private ResponseEntity<AuthResponse> respond(AuthResult result, HttpStatus status) {
        ResponseCookie cookie = refreshCookieFactory.build(result.rawRefreshToken());
        AuthResponse body = AuthResponse.of(
                result.accessToken(), result.accessTokenTtlSeconds(), result.user());
        return ResponseEntity.status(status)
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(body);
    }
}
