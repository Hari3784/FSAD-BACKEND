package com.klu.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.klu.backend.model.User;

public interface UserRepository extends JpaRepository<User, Long> {
    User findByEmail(String email);
    User findByName(String name);
}