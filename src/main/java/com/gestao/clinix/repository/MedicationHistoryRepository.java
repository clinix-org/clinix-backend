package com.gestao.clinix.repository;

import com.gestao.clinix.entity.MedicationHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicationHistoryRepository extends JpaRepository<MedicationHistory, Long> {
}
