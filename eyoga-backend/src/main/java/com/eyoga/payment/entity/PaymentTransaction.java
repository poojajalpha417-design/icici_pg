package com.eyoga.payment.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payment_transactions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PaymentTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "portal_id", nullable = false)
    private Long portalId;

    @Column(name = "mobile", nullable = false, length = 15)
    private String mobile;

    @Column(name = "click_id", length = 200)
    private String clickId;

    @Column(name = "merchant_tran_id", nullable = false, unique = true, length = 100)
    private String merchantTranId;

    @Column(name = "bill_number", length = 100)
    private String billNumber;

    @Column(name = "plan_code", nullable = false, length = 50)
    private String planCode;

    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(name = "status", nullable = false, length = 30)
    private String status;

    @Column(name = "icici_ref_id", length = 200)
    private String iciciRefId;

    @Column(name = "signed_qr_data", columnDefinition = "TEXT")
    private String signedQrData;

    @Column(name = "payer_va", length = 200)
    private String payerVa;

    @Column(name = "payer_name", length = 200)
    private String payerName;

    @Column(name = "payer_mobile", length = 15)
    private String payerMobile;

    @Column(name = "bank_rrn", length = 100)
    private String bankRrn;

    @Column(name = "response_code", length = 20)
    private String responseCode;

    @Column(name = "response_message", length = 500)
    private String responseMessage;

    @Column(name = "raw_request_json", columnDefinition = "LONGTEXT")
    private String rawRequestJson;

    @Column(name = "raw_response_json", columnDefinition = "LONGTEXT")
    private String rawResponseJson;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
