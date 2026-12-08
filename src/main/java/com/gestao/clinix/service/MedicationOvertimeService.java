package com.gestao.clinix.service;

import com.gestao.clinix.dto.MedicationOvertimeResponse;
import com.gestao.clinix.dto.MedicationRequest;
import com.gestao.clinix.dto.MedicationResponse;
import com.gestao.clinix.dto.MedicationSnapshot;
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
import java.util.stream.IntStream;

@Service
public class MedicationOvertimeService {
    private final String DUPLICATE_VERSION_MESSAGE = "Versão do medicamento já reservada no último histórico";
    private MedicationOvertimeRepository repository;

    public MedicationOvertimeService(MedicationOvertimeRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public MedicationOvertimeResponse saveSnapshot(MedicationSnapshot medication, String username) {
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

        if(verifyDuplicateVersion(medication))
            throw new DuplicateResourceException(DUPLICATE_VERSION_MESSAGE);
        else
            repository.saveAndFlush(medicationOvertime);
        return toResponse(medicationOvertime);
    }

    private boolean verifyDuplicateVersion(MedicationSnapshot medication){
        List<MedicationOvertime> medicationOvertimeList = repository.findByMedicationId(medication.id());
        medicationOvertimeList.sort(Comparator.comparing(MedicationOvertime::getUpdatedAt).reversed());

        if(!medicationOvertimeList.isEmpty()){
            var lastMedication = medicationOvertimeList.getFirst();
            boolean allSameValues =
                    Objects.equals(medication.medicationName(), lastMedication.getMedicationName()) &&
                    Objects.equals(medication.category(), lastMedication.getCategory()) &&
                    Objects.equals(medication.manufacturer(), lastMedication.getManufacturer()) &&
                    Objects.equals(medication.quantity(), lastMedication.getQuantity()) &&
                    Objects.equals(medication.presentationFormat(), lastMedication.getPresentationFormat()) &&
                    Objects.equals(medication.status(), lastMedication.getStatus()) &&
                    compareIngredients(medication, lastMedication);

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

    private boolean compareIngredients(MedicationSnapshot medication, MedicationOvertime lastMedication) {
        return medication.activeIngredient().size() == lastMedication.getActiveIngredient().size()
                && IntStream.range(0, medication.activeIngredient().size())
                .allMatch(i -> {
                    var a = medication.activeIngredient().get(i);
                    var b = lastMedication.getActiveIngredient().get(i);
                    return Objects.equals(a.getName(), b.getName())
                            && Objects.equals(a.getDosage(), b.getDosage())
                            && Objects.equals(a.getUnitMeasurement(), b.getUnitMeasurement());
                });
    }
}
