package com.sudhan.system_observability_ai.repository;

import com.sudhan.system_observability_ai.entity.TelemetrySnapshot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TelemetryRepository extends JpaRepository<TelemetrySnapshot, Long> {

    // Spring magically turns this method name into a SQL query!
    List<TelemetrySnapshot> findByTimestampAfter(LocalDateTime time);
}