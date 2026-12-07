package com.example.backend.auth.service;

import com.example.backend.auth.dto.LoginRequest;
import com.example.backend.auth.dto.LoginResponse;
import com.example.backend.company.entity.Company;
import com.example.backend.company.repository.CompanyRepository;
import com.example.backend.user.entity.AppUser;
import com.example.backend.user.repository.AppUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private static final String BAD_CREDENTIALS = "Invalid username or password";

    private final AppUserRepository users;
    private final CompanyRepository companies;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final String dummyHash;

    public AuthService(AppUserRepository users, CompanyRepository companies,
                       PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.users = users;
        this.companies = companies;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        // Used to spend the same time when the username does not exist.
        this.dummyHash = passwordEncoder.encode("not-a-real-password");
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        AppUser user = users.findByUsernameIgnoreCase(request.username().trim())
                .filter(AppUser::isActive)
                .orElse(null);

        if (user == null) {
            passwordEncoder.matches(request.password(), dummyHash);
            throw unauthorized();
        }
        if (!passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw unauthorized();
        }

        Company company = companies.findById(user.getCompanyId())
                .filter(Company::isActive)
                .orElseThrow(AuthService::unauthorized);

        return new LoginResponse(
                jwtService.generateToken(user),
                "Bearer",
                jwtService.getExpirationSeconds(),
                user.getUsername(),
                user.getFullName(),
                user.getRole().name(),
                company.getId(),
                company.getName());
    }

    private static ResponseStatusException unauthorized() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, BAD_CREDENTIALS);
    }
}