package com.eyoga.payment.repository;

import com.eyoga.payment.entity.VideoAccessLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VideoAccessLogRepository extends JpaRepository<VideoAccessLog, Long> {
}
