package com.eyoga.payment.repository;

import com.eyoga.payment.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    Optional<Subscription> findTopByMobileAndPortalIdAndStatusOrderByEndDateDesc(
            String mobile, Long portalId, String status);

    boolean existsByMobileAndPortalIdAndStatusAndEndDateGreaterThanEqual(
            String mobile, Long portalId, String status, LocalDate today);
}
