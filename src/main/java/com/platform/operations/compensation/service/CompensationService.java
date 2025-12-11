package com.platform.operations.compensation.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CompensationService {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void createCompensationRecord(String employeeId, String organizationId, BigDecimal salary, LocalDate startDate) {
        log.info("Creating compensation record for employee: {}", employeeId);

        String compensationId = UUID.randomUUID().toString();

        Map<String, Object> compensationRecord = Map.of(
            "compensationId", compensationId,
            "employeeId", employeeId,
            "organizationId", organizationId,
            "baseSalary", salary,
            "currency", "USD",
            "payFrequency", "MONTHLY",
            "effectiveDate", startDate,
            "status", "ACTIVE"
        );

        // Publish compensation created event
        kafkaTemplate.send("operations.compensation.created", employeeId, compensationRecord);

        log.info("Compensation record created with ID: {}", compensationId);
    }
}

