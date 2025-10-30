package com.manan.tablemate.service;

import com.manan.tablemate.entity.User;
import com.manan.tablemate.repo.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
  private final UserRepository repo;
  private final PasswordEncoder encoder;

  public User registerUser(String email, String rawPassword, String fullName) {
    String normEmail = email == null ? null : email.trim().toLowerCase();
    if (normEmail == null || normEmail.isEmpty()) throw new IllegalArgumentException("Email required");
    if (repo.existsByEmail(normEmail)) throw new IllegalArgumentException("Email already registered");
    User u = new User();
    u.setEmail(normEmail);
    u.setPassword(encoder.encode(rawPassword));
    u.setFullName(fullName);
    u.setRole("USER");
    return repo.save(u);
  }
}
