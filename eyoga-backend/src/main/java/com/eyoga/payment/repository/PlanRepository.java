package com.eyoga.payment.repository;

import com.eyoga.payment.entity.Plan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PlanRepository extends JpaRepository<Plan, Long> {
    List<Plan> findByPortalIdAndActiveTrue(Long portalId);
    Optional<Plan> findByPortalIdAndPlanCodeAndActiveTrue(Long portalId, String planCode);
}
