package com.example.OneStopBeautySchoolProject.repositories;

import com.example.OneStopBeautySchoolProject.models.Account;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByUsername(String username);
    Optional<Account> findByEmail(String email);

    @org.springframework.data.jpa.repository.Query("SELECT COUNT(a) FROM Account a WHERE a.role IN ('student', 'ROLE_STUDENT', 'USER')")
    Long countStudents();

    @org.springframework.data.jpa.repository.Query("SELECT a FROM Account a WHERE a.role IN ('student', 'ROLE_STUDENT', 'USER') AND " +
           "(LOWER(a.username) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(a.email) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(a.firstName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(a.lastName) LIKE LOWER(CONCAT('%', :query, '%')))")
    java.util.List<Account> searchStudents(@org.springframework.data.repository.query.Param("query") String query);
}
