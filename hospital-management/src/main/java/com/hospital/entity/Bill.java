package com.hospital.entity;

import com.hospital.enums.BillStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bills")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Bill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "bill_number", unique = true, nullable = false)
    private String billNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "patient_id", nullable = false)
    private Patient patient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admission_id")
    private Admission admission;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "appointment_id")
    private Appointment appointment;

    @Column(name = "consultation_charge")
    private Double consultationCharge = 0.0;

    @Column(name = "bed_charge")
    private Double bedCharge = 0.0;

    @Column(name = "medicine_charge")
    private Double medicineCharge = 0.0;

    @Column(name = "lab_charge")
    private Double labCharge = 0.0;

    @Column(name = "other_charge")
    private Double otherCharge = 0.0;

    @Column(name = "discount_percent")
    private Double discountPercent = 0.0;

    @Column(name = "tax_percent")
    private Double taxPercent = 18.0;

    @Column(name = "total_amount")
    private Double totalAmount;

    @Column(name = "paid_amount")
    private Double paidAmount = 0.0;

    @Enumerated(EnumType.STRING)
    private BillStatus status = BillStatus.PENDING;

    @Column(name = "payment_method")
    private String paymentMethod;

    private String notes;

    @Column(name = "generated_at")
    private LocalDateTime generatedAt;

    @Column(name = "paid_at")
    private LocalDateTime paidAt;

    @OneToMany(mappedBy = "bill", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<BillItem> billItems = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        generatedAt = LocalDateTime.now();
    }

    public Double getSubTotal() {
        return consultationCharge + bedCharge + medicineCharge + labCharge + otherCharge;
    }

    public Double getDiscountAmount() {
        return getSubTotal() * discountPercent / 100;
    }

    public Double getTaxAmount() {
        return (getSubTotal() - getDiscountAmount()) * taxPercent / 100;
    }

    public Double calculateTotal() {
        return getSubTotal() - getDiscountAmount() + getTaxAmount();
    }

    public Double getDueAmount() {
        return totalAmount - paidAmount;
    }
}
