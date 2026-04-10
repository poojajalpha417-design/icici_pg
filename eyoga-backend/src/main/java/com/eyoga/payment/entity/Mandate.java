package com.eyoga.payment.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "mandates")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Mandate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "payment_transaction_id", nullable = false)
    private Long paymentTransactionId;

    @Column(name = "mobile", nullable = false, length = 15)
    private String mobile;

    @Column(name = "merchant_tran_id", nullable = false, unique = true, length = 100)
    private String merchantTranId;

    @Column(name = "umn", length = 300)
    private String umn;

    @Column(name = "mandate_status", nullable = false, length = 30)
    private String mandateStatus;

    @Column(name = "frequency_code", nullable = false, length = 10)
    private String frequencyCode;

    @Column(name = "debit_day", length = 10)
    private String debitDay;

    @Column(name = "debit_rule", length = 20)
    private String debitRule;

    @Column(name = "validity_start_date")
    private LocalDate validityStartDate;

    @Column(name = "validity_end_date")
    private LocalDate validityEndDate;

    @Column(name = "auto_execute", nullable = false)
    private boolean autoExecute;

    @Column(name = "revokable", nullable = false)
    private boolean revokable;

    @Column(name = "block_fund", nullable = false)
    private boolean blockFund;

    @Column(name = "last_execute_at")
    private LocalDateTime lastExecuteAt;

    @Column(name = "retry_count", nullable = false)
    private int retryCount;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
