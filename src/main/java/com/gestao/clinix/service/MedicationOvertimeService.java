package com.gestao.clinix.service;

import com.gestao.clinix.dto.MedicationOvertimeResponse;
import com.gestao.clinix.dto.MedicationRequest;
import com.gestao.clinix.dto.MedicationResponse;
import com.gestao.clinix.dto.MedicationSnapshot;
import com.gestao.clinix.entity.Medication;
import com.gestao.clinix.entity.MedicationOvertime;
import com.gestao.clinix.exception.DataIntegrityException;
import com.gestao.clinix.exception.DuplicateResourceException;
import com.gestao.clinix.repository.MedicationOvertimeRepository;
import jakarta.transaction.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.task.DelegatingSecurityContextAsyncTaskExecutor;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.IntStream;

@Service
public class MedicationOvertimeService {
    private final String PERSIST_ERROR = "Erro ao persistir o histórico do medicamento";
    private MedicationOvertimeRepository repository;

    public MedicationOvertimeService(MedicationOvertimeRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public MedicationResponse saveSnapshot(MedicationSnapshot medication,
                                                   String username, MedicationRequest  request) {
        MedicationOvertime medicationOvertime = new MedicationOvertime();
        medicationOvertime.setMedicationId(medication.id());
        medicationOvertime.setMedicationName(medication.medicationName());
        medicationOvertime.setCategory(medication.category());
        medicationOvertime.setManufacturer(medication.manufacturer());
        medicationOvertime.setQuantity(medication.quantity());
        medicationOvertime.setStatus(medication.status());
        medicationOvertime.setPresentationFormat(medication.presentationFormat());
        medicationOvertime.setActiveIngredient(medication.activeIngredient());
        medicationOvertime.setUpdatedAt(Instant.now());
        medicationOvertime.setUpdatedBy(username);

        try {
            repository.saveAndFlush(medicationOvertime);
        } catch (DataIntegrityException exception) {
            throw new DataIntegrityException(PERSIST_ERROR);
        }
        return toResponse(medicationOvertime, request);
    }

    private MedicationResponse toResponse(MedicationOvertime medicationOvertime, MedicationRequest  request) {
        return new MedicationResponse(medicationOvertime.getMedicationId(), request.medicationName(),
                request.activeIngredient().stream().map(ingredient ->
                        new MedicationRequest.Ingredient(ingredient.name(), ingredient.dosage(),
                                ingredient.unitMeasurement())).toList(),
                request.category(), request.presentationFormat(), request.manufacturer(),
                medicationOvertime.getQuantity(), medicationOvertime.getStatus(), medicationOvertime.getUpdatedAt(), medicationOvertime.getUpdatedBy());
    }
}
