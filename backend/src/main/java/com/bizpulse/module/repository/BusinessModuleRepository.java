package com.bizpulse.module.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bizpulse.module.BusinessModule;

public interface BusinessModuleRepository extends JpaRepository<BusinessModule, Long> {

    List<BusinessModule> findAllByBusinessId(Long businessId);

    Optional<BusinessModule> findByBusinessIdAndModuleCode(Long businessId, String moduleCode);
}