package com.manan.tablemate.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.manan.tablemate.service.MailService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class PagesController {

  private final MailService mailService;
   
  @GetMapping("/about")
  public String about(Model model) {
    model.addAttribute("title", "About TableMate");
    return "about";
  }

  @GetMapping("/contact")
  public String contact(Model model) {
    model.addAttribute("title", "Contact TableMate");
    if (!model.containsAttribute("form")) {
      model.addAttribute("form", new ContactForm());
    }
    return "contact";
  }

  @PostMapping("/contact")
  public String submitContact(
      @Valid @ModelAttribute("form") ContactForm form,
      BindingResult br,
      RedirectAttributes redirectAttributes
  ) {
    if (br.hasErrors()) {
      // Store the form and error flag for the next GET request
      redirectAttributes.addFlashAttribute("org.springframework.validation.BindingResult.form", br);
      redirectAttributes.addFlashAttribute("form", form);
      redirectAttributes.addFlashAttribute("contactError", true);
      return "redirect:/contact";
    }

    // Send emails
    mailService.sendContactMessage(form.getName(), form.getEmail(), form.getSubject(), form.getMessage());

    // Redirect with success flag (shows green tick)
    return "redirect:/contact?sent";
  }

  @Data
  public static class ContactForm {
    @NotBlank
    @Size(max = 100)
    private String name;

    @NotBlank
    @Email
    private String email;

    @Size(max = 150)
    private String subject;

    @NotBlank
    @Size(max = 2000)
    private String message;
  }
}
