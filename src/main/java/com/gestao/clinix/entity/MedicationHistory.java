package com.gestao.clinix.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name="medications_history")
public class MedicationHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "medication_id", nullable = false)
    private Long medicationId;
    @Column(name = "medication_name", nullable = false, length = 200)
    private String medicationName;
    @Column(nullable = false, length = 50)
    private String category;
    @Column(name = "presentation_format", nullable = false, length = 50)
    private String presentationFormat;
    @Column(nullable = false, length = 200)
    private String manufacturer;
    @Column(nullable = false)
    private int quantity;
    @Column(nullable = false, length = 30)
    private String status;
    @Column(name = "updated_at", nullable = false, updatable = false)
    private Instant updatedAt;
    @Column(name = "updated_by", nullable = false, updatable = false)
    private String updatedBy;


    @ElementCollection
    @org.hibernate.annotations.BatchSize(size = 100)
    @CollectionTable(name = "medication_history_active_ingredients",
            joinColumns = @JoinColumn(name = "medication_history_id"))
    @OrderColumn(name = "ingredient_order")
    private List<MedicationIngredientHistory> activeIngredient = new ArrayList<>();

    public List<MedicationIngredientHistory> getActiveIngredient() {
        return activeIngredient;
    }
    public void setActiveIngredient(List<MedicationIngredientHistory> ingredients) {
        this.activeIngredient.clear();

        if (ingredients != null) {
            this.activeIngredient.addAll(ingredients);
        }
    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getMedicationId() { return medicationId; }
    public void setMedicationId(Long medicationId) { this.medicationId = medicationId; }
    public String getMedicationName() { return medicationName; }
    public void setMedicationName(String medicationName) { this.medicationName = medicationName; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getPresentationFormat() { return presentationFormat; }
    public void setPresentationFormat(String presentationFormat) { this.presentationFormat = presentationFormat; }
    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
    public String getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }
}
