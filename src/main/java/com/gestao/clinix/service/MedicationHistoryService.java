package com.gestao.clinix.service;

import com.gestao.clinix.dto.MedicationSnapshot;
import com.gestao.clinix.entity.MedicationHistory;
import com.gestao.clinix.entity.MedicationIngredientHistory;
import com.gestao.clinix.exception.DataIntegrityException;
import com.gestao.clinix.repository.MedicationHistoryRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MedicationHistoryService {
    private final String PERSIST_ERROR = "Erro ao persistir o histórico do medicamento";
    private MedicationHistoryRepository repository;

    public MedicationHistoryService(MedicationHistoryRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void saveSnapshot(MedicationSnapshot medication) {
        MedicationHistory medicationHistory = new MedicationHistory();
        medicationHistory.setMedicationId(medication.id());
        medicationHistory.setMedicationName(medication.medicationName());
        medicationHistory.setCategory(medication.category());
        medicationHistory.setManufacturer(medication.manufacturer());
        medicationHistory.setQuantity(medication.quantity());
        medicationHistory.setStatus(medication.status());
        medicationHistory.setPresentationFormat(medication.presentationFormat());
        medicationHistory.setUpdatedAt(medication.updatedAt());
        medicationHistory.setUpdatedBy(medication.updatedBy());

        medicationHistory.setActiveIngredient(
                medication.activeIngredient() == null
                        ? List.of()
                        : medication.activeIngredient().stream()
                        .map(ingredient -> new MedicationIngredientHistory(
                                ingredient.getName(),
                                ingredient.getDosage(),
                                ingredient.getUnitMeasurement()
                        ))
                        .toList()
        );

        try {
            repository.saveAndFlush(medicationHistory);
        } catch (DataIntegrityException exception) {
            throw new DataIntegrityException(PERSIST_ERROR);
        }
    }
}
