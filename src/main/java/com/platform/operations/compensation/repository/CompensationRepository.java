package com.platform.operations.compensation.repository;

import com.platform.operations.compensation.domain.model.Compensation;
import com.platform.operations.compensation.domain.model.CompensationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompensationRepository extends JpaRepository<Compensation, String> {
    List<Compensation> findByOrganizationId(String organizationId);
    Optional<Compensation> findByEmployeeIdAndStatus(String employeeId, CompensationStatus status);
    List<Compensation> findByEmployeeIdOrderByEffectiveDateDesc(String employeeId);
    
    @Query("SELECT c FROM Compensation c WHERE c.organizationId = :orgId AND c.status = 'ACTIVE'")
    List<Compensation> findActiveCompensations(String orgId);
    
    @Query("SELECT AVG(c.baseSalary) FROM Compensation c WHERE c.organizationId = :orgId AND c.status = 'ACTIVE'")
    Double getAverageSalary(String orgId);
}

