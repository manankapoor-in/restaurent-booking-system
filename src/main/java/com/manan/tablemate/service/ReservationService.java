package com.manan.tablemate.service;

import com.manan.tablemate.entity.DiningTable;
import com.manan.tablemate.entity.Reservation;
import com.manan.tablemate.repo.DiningTableRepository;
import com.manan.tablemate.repo.ReservationRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReservationService {
  private final ReservationRepository reservations;
  private final DiningTableRepository tables;
  private final MailService mailService;

  public List<DiningTable> availableTables(LocalDate date, LocalTime time, int partySize) {
  List<Reservation> reserved = reservations.findByDateAndTime(date, time);
  List<Long> takenIds = reserved.stream().map(r -> r.getTableRef().getId()).collect(java.util.stream.Collectors.toList());
    return tables.findAll().stream()
      .filter(DiningTable::isActive)
      .filter(t -> t.getCapacity() >= partySize)
      .filter(t -> !takenIds.contains(t.getId()))
      .collect(Collectors.toList());
  }

  public Optional<Reservation> createReservation(Long tableId, LocalDate date, LocalTime time,
                                                 int partySize, String name, String email, String phone) {
    DiningTable table = tables.findById(tableId).orElseThrow();
    boolean clash = reservations.existsByTableRefAndDateAndTime(table, date, time);
    if (clash) return Optional.empty();
    Reservation r = new Reservation();
    r.setTableRef(table);
    r.setDate(date);
    r.setTime(time);
    r.setPartySize(partySize);
    r.setCustomerName(name);
    r.setCustomerEmail(email);
    r.setCustomerPhone(phone);
    r = reservations.save(r);
    mailService.sendBookingConfirmation(r);
    return Optional.of(r);
  }
}
