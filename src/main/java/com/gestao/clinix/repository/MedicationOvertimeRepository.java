package com.gestao.clinix.repository;

import com.gestao.clinix.entity.MedicationOvertime;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MedicationOvertimeRepository extends JpaRepository<MedicationOvertime, Long> {
    List<MedicationOvertime> findByMedicationId(Long id);
}
