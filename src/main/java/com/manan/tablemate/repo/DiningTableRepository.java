package com.manan.tablemate.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.manan.tablemate.entity.DiningTable;

public interface DiningTableRepository extends JpaRepository<DiningTable, Long> {
  boolean existsByCode(String code);
}
