package com.example.OneStopBeautySchoolProject.controllers;

import com.example.OneStopBeautySchoolProject.models.Account;
import com.example.OneStopBeautySchoolProject.repositories.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final AccountRepository accountRepository;

    @GetMapping("/me")
    public ResponseEntity<Account> getMyProfile(Authentication authentication) {
        String username = authentication.getName();
        return accountRepository.findByUsername(username)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/me")
    public ResponseEntity<?> updateMyProfile(Authentication authentication, @RequestBody Account updateData) {
        String username = authentication.getName();
        Account account = accountRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Only update editable fields
        account.setFirstName(updateData.getFirstName());
        account.setMiddleName(updateData.getMiddleName());
        account.setLastName(updateData.getLastName());
        account.setPhone(updateData.getPhone());
        account.setAddress(updateData.getAddress());
        account.setCity(updateData.getCity());
        account.setState(updateData.getState());
        account.setZipCode(updateData.getZipCode());

        // Username and Email are locked as per plan
        
        accountRepository.save(account);
        return ResponseEntity.ok(account);
    }

    @GetMapping("/students")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<java.util.List<Account>> getAllStudents() {
        java.util.List<Account> students = accountRepository.findAll().stream()
                .filter(a -> a.getRole() != null && 
                            ("student".equalsIgnoreCase(a.getRole().trim()) || 
                             "ROLE_STUDENT".equalsIgnoreCase(a.getRole().trim()) ||
                             "USER".equalsIgnoreCase(a.getRole().trim())))
                .collect(java.util.stream.Collectors.toList());
        return ResponseEntity.ok(students);
    }

    @GetMapping("/students/search")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<java.util.List<Account>> searchStudents(@RequestParam("q") String query) {
        if (query == null || query.trim().isEmpty()) {
            return ResponseEntity.ok(java.util.Collections.emptyList());
        }
        java.util.List<Account> students = accountRepository.searchStudents(query.trim());
        // Cap results at 10 to avoid huge payloads
        if (students.size() > 10) {
            students = students.subList(0, 10);
        }
        return ResponseEntity.ok(students);
    }
}
