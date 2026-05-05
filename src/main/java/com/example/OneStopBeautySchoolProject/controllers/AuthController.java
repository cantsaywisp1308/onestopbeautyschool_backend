package com.example.OneStopBeautySchoolProject.controllers;

import com.example.OneStopBeautySchoolProject.models.Account;
import com.example.OneStopBeautySchoolProject.repositories.AccountRepository;
import com.example.OneStopBeautySchoolProject.requests.LoginRequest;
import com.example.OneStopBeautySchoolProject.requests.RegisterRequest;
import com.example.OneStopBeautySchoolProject.responses.AuthResponse;
import com.example.OneStopBeautySchoolProject.security.CustomUserDetails;
import com.example.OneStopBeautySchoolProject.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final com.example.OneStopBeautySchoolProject.services.GoogleAuthService googleAuthService;

    @PostMapping("/google")
    public ResponseEntity<?> googleLogin(@RequestBody java.util.Map<String, String> request) {
        String token = request.get("token");
        try {
            com.google.api.client.googleapis.auth.oauth2.GoogleIdToken.Payload payload = googleAuthService.verifyToken(token);
            String email = payload.getEmail();
            
            // 1. Find existing account by email
            Account account = accountRepository.findByEmail(email).orElse(null);
            
            if (account == null) {
                // 2. Create new account if not exists
                account = new Account();
                account.setEmail(email);
                account.setFirstName((String) payload.get("given_name"));
                account.setLastName((String) payload.get("family_name"));
                
                // Generate a unique username
                String baseUsername = email.split("@")[0];
                String uniqueUsername = baseUsername;
                int suffix = 1;
                while (accountRepository.findByUsername(uniqueUsername).isPresent()) {
                    uniqueUsername = baseUsername + "_" + (int)(Math.random() * 10000);
                    // To be really safe, we could use a counter, but random + loop is fine here
                    if (suffix++ > 10) break; // Infinite loop safety
                }
                
                account.setUsername(uniqueUsername);
                account.setRole("student");
                account.setAuthProvider("GOOGLE");
                accountRepository.save(account);

            } else if (!"GOOGLE".equals(account.getAuthProvider())) {
                // 3. Link existing account to Google if not already linked
                account.setAuthProvider("GOOGLE");
                accountRepository.save(account);
            }

            // 4. Generate JWT
            java.util.Map<String, Object> claims = new java.util.HashMap<>();
            claims.put("role", account.getRole());
            String jwtToken = jwtService.generateToken(claims, new CustomUserDetails(account));
            return ResponseEntity.ok(new AuthResponse(jwtToken));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Google authentication failed: " + e.getMessage());
        }
    }

    @PostMapping("/register")

    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        if (accountRepository.findByUsername(request.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body("Username is already taken.");
        }
        if (request.getEmail() != null && accountRepository.findByEmail(request.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("Email is already in use.");
        }

        Account account = new Account();
        account.setUsername(request.getUsername());
        account.setPassword(passwordEncoder.encode(request.getPassword()));
        // Force role to student for public registration
        account.setRole("student");

        account.setFirstName(request.getFirstName());
        account.setMiddleName(request.getMiddleName());
        account.setLastName(request.getLastName());
        account.setEmail(request.getEmail());
        account.setPhone(request.getPhone());
        account.setAddress(request.getAddress());
        account.setCity(request.getCity());
        account.setState(request.getState());
        account.setZipCode(request.getZipCode());

        accountRepository.save(account);

        java.util.Map<String, Object> claims = new java.util.HashMap<>();
        claims.put("role", account.getRole());
        String jwtToken = jwtService.generateToken(claims, new CustomUserDetails(account));
        return ResponseEntity.ok(new AuthResponse(jwtToken));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));

        Account account = accountRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found"));

        java.util.Map<String, Object> claims = new java.util.HashMap<>();
        claims.put("role", account.getRole());
        String jwtToken = jwtService.generateToken(claims, new CustomUserDetails(account));
        return ResponseEntity.ok(new AuthResponse(jwtToken));
    }
}
