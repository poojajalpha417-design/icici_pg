package com.eyoga.payment.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "video_access_logs")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class VideoAccessLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "mobile", nullable = false, length = 15)
    private String mobile;

    @Column(name = "video_id", nullable = false, length = 200)
    private String videoId;

    @Column(name = "access_granted", nullable = false)
    private boolean accessGranted;

    @Column(name = "plan_code", length = 50)
    private String planCode;

    @Column(name = "subscription_id")
    private Long subscriptionId;

    @CreationTimestamp
    @Column(name = "accessed_at", updatable = false)
    private LocalDateTime accessedAt;
}
