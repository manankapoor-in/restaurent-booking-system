package com.manan.tablemate.util;

import com.manan.tablemate.entity.DiningTable;
import com.manan.tablemate.entity.User;
import com.manan.tablemate.repo.DiningTableRepository;
import com.manan.tablemate.repo.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {
  private final UserRepository users;
  private final DiningTableRepository tables;
  private final PasswordEncoder encoder;

  @Override
  public void run(String... args) {
    if (users.count() == 0) {
      User admin = new User(null, "admin@rbs.local", encoder.encode("admin123"), "Admin", "ADMIN");
      users.save(admin);
    }
    if (tables.count() == 0) {
      tables.save(new DiningTable(null, "T1", 2, true));
      tables.save(new DiningTable(null, "T2", 4, true));
      tables.save(new DiningTable(null, "T3", 4, true));
      tables.save(new DiningTable(null, "T4", 6, true));
    }
  }
}
