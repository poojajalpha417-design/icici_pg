package com.eyoga.payment.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "callback_logs")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class CallbackLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "merchant_tran_id", length = 100)
    private String merchantTranId;

    @Column(name = "txn_status", length = 30)
    private String txnStatus;

    @Column(name = "umn", length = 300)
    private String umn;

    @Column(name = "bank_rrn", length = 100)
    private String bankRrn;

    @Column(name = "response_code", length = 20)
    private String responseCode;

    @Column(name = "response_description", length = 500)
    private String responseDescription;

    @Column(name = "raw_payload", columnDefinition = "LONGTEXT")
    private String rawPayload;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;
}
