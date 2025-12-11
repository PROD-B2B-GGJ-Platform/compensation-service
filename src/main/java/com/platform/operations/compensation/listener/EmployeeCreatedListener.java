package com.platform.operations.compensation.listener;

import com.platform.events.models.EmployeeCreatedEvent;
import com.platform.operations.compensation.service.CompensationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class EmployeeCreatedListener {

    private final CompensationService compensationService;

    @KafkaListener(topics = "employee.profile.created", groupId = "compensation-service")
    public void handleEmployeeCreated(EmployeeCreatedEvent event) {
        log.info("Received employee created event. Creating compensation record: {}", event.getEmployeeId());

        try {
            compensationService.createCompensationRecord(
                event.getEmployeeId(),
                event.getOrganizationId(),
                event.getSalary(),
                event.getStartDate()
            );

            log.info("Compensation record created for employee: {}", event.getEmployeeId());
        } catch (Exception e) {
            log.error("Failed to create compensation record", e);
        }
    }
}

