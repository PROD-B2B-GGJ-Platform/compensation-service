package com.platform.operations.compensation.domain.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "compensations")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Compensation {
    
    @Id
    private String compensationId;
    
    @Column(nullable = false)
    private String organizationId;
    
    @Column(nullable = false)
    private String employeeId;
    
    @Column(nullable = false)
    private BigDecimal baseSalary;
    
    @Column(nullable = false)
    private String currency;
    
    @Enumerated(EnumType.STRING)
    private PayFrequency payFrequency;
    
    private BigDecimal bonus;
    private BigDecimal commission;
    private BigDecimal allowances;
    
    private String benefits; // JSON or comma-separated
    
    private BigDecimal stockOptions;
    private Integer stockOptionsVested;
    
    private LocalDate effectiveDate;
    private LocalDate nextReviewDate;
    
    @Enumerated(EnumType.STRING)
    private CompensationStatus status;
    
    @Column(length = 2000)
    private String notes;
    
    private String approvedBy;
    private LocalDate approvedDate;
    
    private LocalDate createdDate;
    private LocalDate lastModifiedDate;
    private String createdBy;
}

