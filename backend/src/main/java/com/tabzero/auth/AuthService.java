package com.tabzero.auth;

import com.tabzero.auth.dto.LoginRequest;
import com.tabzero.auth.dto.RegisterRequest;
import com.tabzero.common.error.ApiException;
import com.tabzero.common.error.ErrorCode;
import com.tabzero.user.User;
import com.tabzero.user.UserRepository;
import com.tabzero.user.UserResponse;
import com.tabzero.user.UserService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            RefreshTokenService refreshTokenService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.refreshTokenService = refreshTokenService;
    }

    @Transactional
    public AuthResult register(RegisterRequest request, String userAgent) {
        String email = UserService.normalizeEmail(request.email());
        if (userRepository.existsByEmail(email)) {
            throw new ApiException(ErrorCode.DUPLICATE, "An account with this email already exists");
        }
        User user = new User(
                email, request.displayName().trim(), passwordEncoder.encode(request.password()));
        try {
            userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException ex) {
            // Lost race on the unique email index.
            throw new ApiException(ErrorCode.DUPLICATE, "An account with this email already exists");
        }
        return issueFor(user, userAgent);
    }

    @Transactional
    public AuthResult login(LoginRequest request, String userAgent) {
        String email = UserService.normalizeEmail(request.email());
        User user = userRepository.findByEmail(email).orElse(null);

        // Constant-ish handling: do not reveal whether the email exists.
        if (user == null || user.getPasswordHash() == null
                || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new ApiException(ErrorCode.INVALID_CREDENTIALS, "Invalid email or password");
        }
        if (!"ACTIVE".equals(user.getAccountStatus())) {
            throw new ApiException(ErrorCode.FORBIDDEN, "Account is not active");
        }
        return issueFor(user, userAgent);
    }

    @Transactional
    public AuthResult refresh(String rawRefreshToken, String userAgent) {
        if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
            throw ApiException.unauthorized("Missing refresh token");
        }
        RefreshTokenService.Issued rotated = refreshTokenService.rotate(rawRefreshToken, userAgent);
        User user = userRepository.findById(rotated.entity().getUserId())
                .orElseThrow(() -> ApiException.unauthorized("Account no longer exists"));
        String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail());
        return new AuthResult(
                accessToken,
                jwtService.accessTokenTtlSeconds(),
                rotated.rawToken(),
                UserResponse.from(user));
    }

    @Transactional
    public void logout(String rawRefreshToken) {
        refreshTokenService.revoke(rawRefreshToken);
    }

    private AuthResult issueFor(User user, String userAgent) {
        String accessToken = jwtService.generateAccessToken(user.getId(), user.getEmail());
        RefreshTokenService.Issued issued = refreshTokenService.issue(user.getId(), userAgent);
        return new AuthResult(
                accessToken,
                jwtService.accessTokenTtlSeconds(),
                issued.rawToken(),
                UserResponse.from(user));
    }
}
