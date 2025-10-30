package com.manan.tablemate.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.manan.tablemate.entity.DiningTable;
import com.manan.tablemate.entity.Reservation;
import com.manan.tablemate.repo.DiningTableRepository;
import com.manan.tablemate.repo.ReservationRepository;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin")
public class AdminController {

    private final DiningTableRepository tables;
    private final ReservationRepository reservations;

    // Dashboard
    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("tableCount", tables.count());
        model.addAttribute("reservationCount", reservations.count());
        return "admin_dashboard";
    }

    // Tables list
    @GetMapping("/tables")
    public String tables(Model model) {
        model.addAttribute("tables", tables.findAll());
        model.addAttribute("form", new DiningTable());
        return "tables_list";
    }

    // Create or update table
    @PostMapping("/tables")
    public String createOrUpdate(@Valid @ModelAttribute("form") DiningTable t, BindingResult br, Model model) {
        if (br.hasErrors()) {
            model.addAttribute("tables", tables.findAll());
            return "tables_list";
        }
        if (t.getId() == null && tables.existsByCode(t.getCode())) {
            br.rejectValue("code", "exists", "Code already exists");
            model.addAttribute("tables", tables.findAll());
            return "tables_list";
        }
        tables.save(t);
        return "redirect:/admin/tables";
    }

    // Toggle table active status
    @GetMapping("/tables/{id}/toggle")
    public String toggle(@PathVariable("id") Long id) {
        DiningTable t = tables.findById(id).orElseThrow();
        t.setActive(!t.isActive());
        tables.save(t);
        return "redirect:/admin/tables";
    }

    // List reservations
    @GetMapping("/reservations")
    public String reservations(Model model) {
        model.addAttribute("reservations", reservations.findAll());
        return "reservations_list";
    }

    // Delete reservation
    @PostMapping("/reservations/{id}/delete")
    public String delete(@PathVariable("id") Long id) {
        reservations.deleteById(id);
        return "redirect:/admin/reservations";
    }

    // Show edit reservation form
    @GetMapping("/reservations/{id}/edit")
    public String editReservation(@PathVariable("id") Long id, Model model) {
        Reservation reservation = reservations.findById(id).orElseThrow();
        model.addAttribute("reservation", reservation);
        model.addAttribute("tables", tables.findAll()); // needed for table dropdown
        return "reservation_edit";
    }

    @PostMapping("/reservations/{id}/edit")
    public String updateReservation(@PathVariable("id") Long id,
                                    @ModelAttribute("reservation") Reservation updated,
                                    Model model) {
        Reservation reservation = reservations.findById(id).orElseThrow();

        // Lookup table entity from selected table ID
        DiningTable table = null;
        if (updated.getTableRef() != null && updated.getTableRef().getId() != null) {
            table = tables.findById(updated.getTableRef().getId()).orElseThrow();
        }

        // Validate if new party size exceeds table capacity
        if (table != null && updated.getPartySize() != 0 && updated.getPartySize() > table.getCapacity()) {
            model.addAttribute("reservation", updated);
            model.addAttribute("tables", tables.findAll());
            model.addAttribute("error", "Party size exceeds selected table capacity (" + table.getCapacity() + ")");
            return "reservation_edit";
        }

        // Validate if increasing party size (new > current)
        if (updated.getPartySize() > reservation.getPartySize()) {
            model.addAttribute("reservation", updated);
            model.addAttribute("tables", tables.findAll());
            model.addAttribute("error", "Cannot increase party size beyond the current reservation's party size.");
            return "reservation_edit"; // show form again with error
        }

        // Update reservation with valid data
        reservation.setCustomerName(updated.getCustomerName());
        reservation.setCustomerEmail(updated.getCustomerEmail());
        reservation.setCustomerPhone(updated.getCustomerPhone());
        reservation.setDate(updated.getDate());
        reservation.setTime(updated.getTime());
        reservation.setPartySize(updated.getPartySize());
        reservation.setTableRef(table);

        reservations.save(reservation);
        return "redirect:/admin/reservations";
    }



}
