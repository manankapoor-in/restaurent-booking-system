package com.manan.tablemate.web;

import com.manan.tablemate.entity.DiningTable;
import com.manan.tablemate.service.ReservationService;

import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/reservations")
public class ReservationController {
  private final ReservationService service;

  @GetMapping("/new")
  public String form(Model model) {
    model.addAttribute("form", new ReservationForm());
    return "reservation_form";
  }

  @PostMapping("/check")
  public String check(@ModelAttribute("form") ReservationForm form, Model model) {
    List<DiningTable> available = service.availableTables(form.getDate(), form.getTime(), form.getPartySize());
    model.addAttribute("available", available);
    return "reservation_form";
  }

  @PostMapping("/create")
  public String create(@ModelAttribute("form") ReservationForm form, Model model) {
    return service.createReservation(form.getTableId(), form.getDate(), form.getTime(), form.getPartySize(),
        form.getCustomerName(), form.getCustomerEmail(), form.getCustomerPhone())
      .map(r -> {
        model.addAttribute("reservation", r);
        return "reservation_success";
      })
      .orElseGet(() -> {
        model.addAttribute("error", "Selected table is no longer available for this slot.");
        List<DiningTable> available = service.availableTables(form.getDate(), form.getTime(), form.getPartySize());
        model.addAttribute("available", available);
        return "reservation_form";
      });
  }

  @Data
  public static class ReservationForm {
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate date = LocalDate.now();

    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime time = LocalTime.of(19,0);

    private int partySize = 2;

    private Long tableId;

    private String customerName;
    private String customerEmail;
    private String customerPhone;
  }
}
