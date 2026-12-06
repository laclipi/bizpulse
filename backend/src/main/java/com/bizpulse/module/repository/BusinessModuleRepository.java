package com.bizpulse.module.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bizpulse.module.BusinessModule;

public interface BusinessModuleRepository extends JpaRepository<BusinessModule, Long> {

    List<BusinessModule> findAllByBusinessId(Long businessId);
}