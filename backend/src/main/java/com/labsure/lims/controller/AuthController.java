package com.labsure.lims.controller;

import com.labsure.lims.dto.LoginRequest;
import com.labsure.lims.dto.LoginResponse;
import com.labsure.lims.dto.UserDto;
import com.labsure.lims.entity.User;
import com.labsure.lims.repository.UserRepository;
import com.labsure.lims.security.JwtAuthenticationFilter;
import com.labsure.lims.security.JwtTokenProvider;
import com.labsure.lims.security.TokenRevocationService;
import com.labsure.lims.service.AuditService;
import com.labsure.lims.service.CurrentUserService;
import com.labsure.lims.service.DtoMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Date;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Login, logout, and current user session endpoints")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final TokenRevocationService revocationService;
    private final UserRepository userRepository;
    private final CurrentUserService currentUserService;
    private final AuditService auditService;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtTokenProvider jwtTokenProvider,
                          TokenRevocationService revocationService,
                          UserRepository userRepository,
                          CurrentUserService currentUserService,
                          AuditService auditService) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.revocationService = revocationService;
        this.userRepository = userRepository;
        this.currentUserService = currentUserService;
        this.auditService = auditService;
    }

    @PostMapping("/login")
    @Operation(summary = "Authenticate user and issue JWT token")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username().trim(), request.password()));
        SecurityContextHolder.getContext().setAuthentication(auth);

        String token = jwtTokenProvider.generateToken(auth);
        User user = userRepository.findByUsernameIgnoreCase(auth.getName())
                .orElseThrow();
        auditService.record(user, "USER_LOGIN", "AUTH", String.valueOf(user.getId()),
                null, Map.of("username", user.getUsername()));

        return ResponseEntity.ok(new LoginResponse(
                token, "Bearer", jwtTokenProvider.getExpirationMs(), DtoMapper.toUserDto(user)));
    }

    @PostMapping("/logout")
    @Operation(summary = "Revoke current JWT token and end session")
    public ResponseEntity<Map<String, String>> logout(HttpServletRequest request) {
        String token = JwtAuthenticationFilter.extractBearerToken(request);
        if (token != null && jwtTokenProvider.validateToken(token)) {
            Date exp = jwtTokenProvider.getExpirationFromToken(token);
            revocationService.revoke(token, exp != null ? exp.toInstant() : Instant.now().plusSeconds(3600));
        }
        try {
            User actor = currentUserService.getCurrentUser();
            auditService.record(actor, "USER_LOGOUT", "AUTH", String.valueOf(actor.getId()), null, null);
        } catch (Exception ignored) {}
        SecurityContextHolder.clearContext();
        return ResponseEntity.ok(Map.of("message", "Logged out successfully"));
    }

    @GetMapping("/me")
    @Operation(summary = "Get currently authenticated user profile")
    public ResponseEntity<UserDto> me() {
        return ResponseEntity.ok(DtoMapper.toUserDto(currentUserService.getCurrentUser()));
    }
}
