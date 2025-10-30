package com.manan.tablemate.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

@Entity
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class User {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Email @NotBlank
  @Column(unique = true, nullable = false)
  private String email;

  @NotBlank
  private String password;

  @NotBlank
  private String fullName;

  @NotBlank
  private String role; // "USER" or "ADMIN"
}
