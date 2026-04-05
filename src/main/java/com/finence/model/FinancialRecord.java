package com.finence.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
 
import java.time.LocalDate;
import java.time.LocalDateTime;
 
@Entity
@Table(name = "financial_records")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FinancialRecord {
 
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
 
    @Column(nullable = false)
    private Double amount;
 
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RecordType type;  // INCOME or EXPENSE
 
    @Column(nullable = false)
    private String category;
 
    @Column(nullable = false)
    private LocalDate date;
 
    @Column(length = 500)
    private String notes;
 
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;
 
    @Column(name = "created_at")
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
 
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
 
    // Soft delete flag
    @Column(nullable = false)
    @Builder.Default
    private boolean deleted = false;
}
 