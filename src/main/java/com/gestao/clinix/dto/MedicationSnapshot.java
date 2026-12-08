package com.gestao.clinix.dto;

import com.gestao.clinix.entity.Medication;
import com.gestao.clinix.entity.MedicationIngredient;
import jakarta.validation.constraints.*;

import java.time.Instant;
import java.util.List;

public record MedicationSnapshot(Long id, String medicationName, String category,  String presentationFormat,
                                 String manufacturer, int quantity, String status, Instant createdAt, String createdBy,
                                 String duplicateKey, List<MedicationIngredient> activeIngredient){
    public static MedicationSnapshot from(Medication medication){
        return new MedicationSnapshot(
                medication.getId(),
                medication.getMedicationName(),
                medication.getCategory(),
                medication.getPresentationFormat(),
                medication.getManufacturer(),
                medication.getQuantity(),
                medication.getStatus(),
                medication.getCreatedAt(),
                medication.getCreatedBy(),
                medication.getDuplicateKey(),
                medication.getActiveIngredient() == null ? List.of() : List.copyOf(medication.getActiveIngredient())
        );
    }
}
