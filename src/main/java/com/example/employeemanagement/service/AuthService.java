package com.example.employeemanagement.service;

import com.example.employeemanagement.dto.AuthResponse;
import com.example.employeemanagement.dto.LoginRequest;
import com.example.employeemanagement.dto.RegisterRequest;
import com.example.employeemanagement.entity.AccountRole;
import com.example.employeemanagement.entity.UserAccount;
import com.example.employeemanagement.exception.InvalidCredentialsException;
import com.example.employeemanagement.exception.UsernameAlreadyExistsException;
import com.example.employeemanagement.repository.UserAccountRepository;
import com.example.employeemanagement.security.JwtTokenService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationServiceException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenService jwtTokenService;

    public AuthService(UserAccountRepository userAccountRepository, PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager, JwtTokenService jwtTokenService) {
        this.userAccountRepository = userAccountRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtTokenService = jwtTokenService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String username = normalizeUsername(request.username());
        if (userAccountRepository.existsByUsernameIgnoreCase(username)) {
            throw new UsernameAlreadyExistsException(username);
        }
        UserAccount account = userAccountRepository.save(new UserAccount(
                username, passwordEncoder.encode(request.password()), AccountRole.USER));
        UserDetails userDetails = org.springframework.security.core.userdetails.User.withUsername(account.getUsername())
                .password(account.getPassword())
                .authorities("ROLE_" + account.getRole().name())
                .build();
        return createAuthResponse(userDetails, account.getRole());
    }

    public AuthResponse login(LoginRequest request) {
        try {
            var authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                    normalizeUsername(request.username()), request.password()));
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            AccountRole role = userAccountRepository.findByUsernameIgnoreCase(userDetails.getUsername())
                    .orElseThrow(() -> new AuthenticationServiceException("Authenticated account was not found"))
                    .getRole();
            return createAuthResponse(userDetails, role);
        } catch (AuthenticationException exception) {
            throw new InvalidCredentialsException();
        }
    }

    private AuthResponse createAuthResponse(UserDetails userDetails, AccountRole role) {
        return new AuthResponse(jwtTokenService.generateToken(userDetails), "Bearer",
                jwtTokenService.getExpirationMs() / 1000, userDetails.getUsername(), role.name());
    }

    private String normalizeUsername(String username) {
        return username.trim().toLowerCase(Locale.ROOT);
    }
}