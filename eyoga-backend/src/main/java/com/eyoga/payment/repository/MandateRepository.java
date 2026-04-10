package com.eyoga.payment.repository;

import com.eyoga.payment.entity.Mandate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface MandateRepository extends JpaRepository<Mandate, Long> {
    Optional<Mandate> findByMerchantTranId(String merchantTranId);
    Optional<Mandate> findByUmn(String umn);
}
