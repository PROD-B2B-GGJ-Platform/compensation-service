package com.platform.operations.compensation.api;

import com.platform.operations.compensation.domain.model.Compensation;
import com.platform.operations.compensation.domain.model.CompensationStatus;
import com.platform.operations.compensation.repository.CompensationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/compensation")
@RequiredArgsConstructor
public class CompensationController {

    private final CompensationRepository compensationRepository;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @PostMapping
    public ResponseEntity<Compensation> createCompensation(
        @RequestHeader("X-Organization-Id") String organizationId,
        @RequestHeader("X-User-Id") String userId,
        @RequestBody Compensation compensation
    ) {
        compensation.setCompensationId(UUID.randomUUID().toString());
        compensation.setOrganizationId(organizationId);
        compensation.setStatus(CompensationStatus.PENDING_APPROVAL);
        compensation.setCreatedDate(LocalDate.now());
        compensation.setCreatedBy(userId);

        Compensation saved = compensationRepository.save(compensation);

        kafkaTemplate.send("operations.compensation.created", Map.of(
            "compensationId", saved.getCompensationId(),
            "employeeId", saved.getEmployeeId(),
            "baseSalary", saved.getBaseSalary()
        ));

        return ResponseEntity.ok(saved);
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<Compensation>> getEmployeeCompensationHistory(
        @PathVariable String employeeId
    ) {
        return ResponseEntity.ok(compensationRepository.findByEmployeeIdOrderByEffectiveDateDesc(employeeId));
    }

    @GetMapping("/employee/{employeeId}/current")
    public ResponseEntity<Compensation> getCurrentCompensation(
        @PathVariable String employeeId
    ) {
        return ResponseEntity.ok(
            compensationRepository.findByEmployeeIdAndStatus(employeeId, CompensationStatus.ACTIVE)
                .orElseThrow(() -> new RuntimeException("No active compensation found"))
        );
    }

    @GetMapping
    public ResponseEntity<List<Compensation>> getAllCompensations(
        @RequestHeader("X-Organization-Id") String organizationId
    ) {
        return ResponseEntity.ok(compensationRepository.findByOrganizationId(organizationId));
    }

    @GetMapping("/active")
    public ResponseEntity<List<Compensation>> getActiveCompensations(
        @RequestHeader("X-Organization-Id") String organizationId
    ) {
        return ResponseEntity.ok(compensationRepository.findActiveCompensations(organizationId));
    }

    @GetMapping("/stats/average-salary")
    public ResponseEntity<Map<String, Double>> getAverageSalary(
        @RequestHeader("X-Organization-Id") String organizationId
    ) {
        Double avg = compensationRepository.getAverageSalary(organizationId);
        return ResponseEntity.ok(Map.of("averageSalary", avg != null ? avg : 0.0));
    }

    @PostMapping("/{compensationId}/approve")
    public ResponseEntity<Compensation> approveCompensation(
        @RequestHeader("X-User-Id") String userId,
        @PathVariable String compensationId
    ) {
        Compensation compensation = compensationRepository.findById(compensationId)
            .orElseThrow(() -> new RuntimeException("Compensation not found"));

        // Supersede any previous active compensation
        compensationRepository.findByEmployeeIdAndStatus(compensation.getEmployeeId(), CompensationStatus.ACTIVE)
            .ifPresent(existing -> {
                existing.setStatus(CompensationStatus.SUPERSEDED);
                compensationRepository.save(existing);
            });

        compensation.setStatus(CompensationStatus.ACTIVE);
        compensation.setApprovedBy(userId);
        compensation.setApprovedDate(LocalDate.now());

        Compensation saved = compensationRepository.save(compensation);

        kafkaTemplate.send("operations.compensation.approved", Map.of(
            "compensationId", saved.getCompensationId(),
            "employeeId", saved.getEmployeeId(),
            "baseSalary", saved.getBaseSalary()
        ));

        return ResponseEntity.ok(saved);
    }

    @PutMapping("/{compensationId}")
    public ResponseEntity<Compensation> updateCompensation(
        @PathVariable String compensationId,
        @RequestBody Compensation updates
    ) {
        Compensation existing = compensationRepository.findById(compensationId)
            .orElseThrow(() -> new RuntimeException("Compensation not found"));

        if (updates.getBaseSalary() != null) existing.setBaseSalary(updates.getBaseSalary());
        if (updates.getBonus() != null) existing.setBonus(updates.getBonus());
        if (updates.getCommission() != null) existing.setCommission(updates.getCommission());
        if (updates.getAllowances() != null) existing.setAllowances(updates.getAllowances());
        if (updates.getBenefits() != null) existing.setBenefits(updates.getBenefits());
        if (updates.getNextReviewDate() != null) existing.setNextReviewDate(updates.getNextReviewDate());
        if (updates.getNotes() != null) existing.setNotes(updates.getNotes());

        existing.setLastModifiedDate(LocalDate.now());

        return ResponseEntity.ok(compensationRepository.save(existing));
    }
}

