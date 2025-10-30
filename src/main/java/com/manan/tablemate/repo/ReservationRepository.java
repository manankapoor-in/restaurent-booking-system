package com.manan.tablemate.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.manan.tablemate.entity.DiningTable;
import com.manan.tablemate.entity.Reservation;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
  List<Reservation> findByDateAndTime(LocalDate date, LocalTime time);
  boolean existsByTableRefAndDateAndTime(DiningTable table, LocalDate date, LocalTime time);
}
