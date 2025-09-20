package com.nimap.user.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.nimap.user.model.EndUser;

public interface EndUserRepository extends JpaRepository<EndUser, String>{
    Optional<EndUser> findByEmailIgnoreCase(String email);
    Optional<EndUser> findByEmail(String email);
    Optional<EndUser> findByUsername(String username);
    Optional<EndUser> findByEmailOrUsername(String email, String username);
}
