package com.gestao.clinix.service;

import com.gestao.clinix.dto.MedicationOvertimeResponse;
import com.gestao.clinix.dto.MedicationRequest;
import com.gestao.clinix.dto.MedicationResponse;
import com.gestao.clinix.entity.Medication;
import com.gestao.clinix.entity.MedicationOvertime;
import com.gestao.clinix.exception.DuplicateResourceException;
import com.gestao.clinix.repository.MedicationOvertimeRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.task.DelegatingSecurityContextAsyncTaskExecutor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

@Service
public class MedicationOvertimeService {
    private final String DUPLICATE_VERSION_MESSAGE = "Versão do medicamento já reservada no último histórico";
    private MedicationOvertimeRepository repository;

    public MedicationOvertimeService(MedicationOvertimeRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public MedicationOvertimeResponse saveSnapshot(Medication medication, String username) {
        MedicationOvertime medicationOvertime = new MedicationOvertime();
        medicationOvertime.setMedicationId(medication.getId());
        medicationOvertime.setMedicationName(medication.getMedicationName());
        medicationOvertime.setCategory(medication.getCategory());
        medicationOvertime.setManufacturer(medication.getManufacturer());
        medicationOvertime.setQuantity(medication.getQuantity());
        medicationOvertime.setStatus(medication.getStatus());
        medicationOvertime.setPresentationFormat(medication.getPresentationFormat());
        medicationOvertime.setActiveIngredient(medication.getActiveIngredient());
        medicationOvertime.setUpdatedAt(Instant.now());
        medicationOvertime.setUpdatedBy(username);

        if(verifyDuplicateVersion(medication))
            throw new DuplicateResourceException(DUPLICATE_VERSION_MESSAGE);
        else
            repository.saveAndFlush(medicationOvertime);
        return toResponse(medicationOvertime);
    }

    private boolean verifyDuplicateVersion(Medication medication){
        List<MedicationOvertime> medicationOvertimeList = repository.findByMedicationId(medication.getId());
        medicationOvertimeList.sort(Comparator.comparing(MedicationOvertime::getUpdatedAt).reversed());

        if(!medicationOvertimeList.isEmpty()){
            var lastMedication = medicationOvertimeList.getFirst();
            boolean allSameValues =
                    Objects.equals(medication.getMedicationName(), lastMedication.getMedicationName()) &&
                    Objects.equals(medication.getCategory(), lastMedication.getCategory()) &&
                    Objects.equals(medication.getManufacturer(), lastMedication.getManufacturer()) &&
                    Objects.equals(medication.getQuantity(), lastMedication.getQuantity()) &&
                    Objects.equals(medication.getPresentationFormat(), lastMedication.getPresentationFormat()) &&
                    Objects.equals(medication.getActiveIngredient(), lastMedication.getActiveIngredient()) &&
                    Objects.equals(medication.getStatus(), lastMedication.getStatus());

            return allSameValues;
        }
        return false;
    }

    private MedicationOvertimeResponse toResponse(MedicationOvertime medicationOvertime) {
        return new MedicationOvertimeResponse(medicationOvertime.getId(), medicationOvertime.getMedicationId(), medicationOvertime.getMedicationName(),
                medicationOvertime.getActiveIngredient().stream().map(ingredient ->
                        new MedicationRequest.Ingredient(ingredient.getName(), ingredient.getDosage(),
                                ingredient.getUnitMeasurement())).toList(),
                medicationOvertime.getCategory(), medicationOvertime.getPresentationFormat(), medicationOvertime.getManufacturer(),
                medicationOvertime.getQuantity(), medicationOvertime.getStatus(), medicationOvertime.getUpdatedAt(), medicationOvertime.getUpdatedBy());
    }
}
