package com.bizpulse.module.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.bizpulse.module.BusinessModule;

public interface BusinessModuleRepository extends JpaRepository<BusinessModule, Long> {

    @EntityGraph(attributePaths = "module")
    List<BusinessModule> findAllByBusinessId(Long businessId);

    @EntityGraph(attributePaths = "module")
    Optional<BusinessModule> findByBusinessIdAndModuleCode(
            Long businessId,
            String moduleCode);

}