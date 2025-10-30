package com.manan.tablemate.web;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.manan.tablemate.service.UserService;

import jakarta.validation.Valid;

@Controller
@RequiredArgsConstructor
public class AuthController {
  private final UserService users;

  @GetMapping("/login")
  public String login() { return "login"; }

  @GetMapping("/register")
  public String register(Model model) {
    model.addAttribute("form", new RegisterForm());
    return "register";
  }

  @PostMapping("/register")
  public String doRegister(@Valid @ModelAttribute("form") RegisterForm form,
                           BindingResult br, Model model) {
    if (br.hasErrors()) return "register";
    try {
      users.registerUser(form.getEmail(), form.getPassword(), form.getFullName());
      // redirect to login with a flag so login page can show a confirmation
      return "redirect:/login?registered";
    } catch (IllegalArgumentException e) {
      br.rejectValue("email", "exists", e.getMessage());
      return "register";
    }
  }

  @Data
  public static class RegisterForm {
    @Email @NotBlank private String email;
    @NotBlank private String password;
    @NotBlank private String fullName;
  }
}
