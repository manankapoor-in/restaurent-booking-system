package com.manan.tablemate.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class Reservation {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(optional = false)
  private DiningTable tableRef;

  @NotNull
  private LocalDate date;

  @NotNull
  private LocalTime time; // start time

  @Min(1)
  private int partySize;

  @NotBlank
  private String customerName;

  @Email @NotBlank
  private String customerEmail;

  //@Pattern(regexp = "[0-9+\- ]{7,15}")
  private String customerPhone;
}
