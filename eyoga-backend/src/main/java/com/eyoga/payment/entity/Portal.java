package com.eyoga.payment.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "portals")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Portal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "portal_name", nullable = false, length = 100)
    private String portalName;

    @Column(name = "pg_name", nullable = false, length = 50)
    private String pgName;

    @Column(name = "currency_code", length = 10)
    private String currencyCode;

    @Column(name = "currency_num", length = 10)
    private String currencyNum;

    @Column(name = "success_url", nullable = false, length = 500)
    private String successUrl;

    @Column(name = "fail_url", nullable = false, length = 500)
    private String failUrl;

    @Column(name = "portal_success_url", nullable = false, length = 500)
    private String portalSuccessUrl;

    @Column(name = "portal_fail_url", nullable = false, length = 500)
    private String portalFailUrl;

    @Column(name = "mandate", nullable = false)
    private boolean mandate;

    @Column(name = "dsp", length = 100)
    private String dsp;

    @Column(name = "dsp_url", length = 500)
    private String dspUrl;

    @Column(name = "logo", length = 500)
    private String logo;

    @Column(name = "banner", length = 500)
    private String banner;

    @Column(name = "active", nullable = false)
    private boolean active;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
