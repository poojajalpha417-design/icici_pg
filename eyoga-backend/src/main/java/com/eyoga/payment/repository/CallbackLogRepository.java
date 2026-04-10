package com.eyoga.payment.repository;

import com.eyoga.payment.entity.CallbackLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CallbackLogRepository extends JpaRepository<CallbackLog, Long> {
}
