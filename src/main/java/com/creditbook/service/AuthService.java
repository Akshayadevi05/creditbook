package com.creditbook.service;
import com.creditbook.dto.LoginRequest;
import com.creditbook.dto.LoginResponse;
import com.creditbook.security.AuthUser;
import com.creditbook.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public LoginResponse login(LoginRequest r) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(r.email().trim().toLowerCase(), r.password()));
        AuthUser user = (AuthUser) auth.getPrincipal();
        String token = jwtService.generateToken(user.getUsername(), user.getRole().name());
        return LoginResponse.of(token, user);
    }
}