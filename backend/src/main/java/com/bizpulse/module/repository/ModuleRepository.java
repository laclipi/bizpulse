package com.bizpulse.module.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bizpulse.module.Module;

public interface ModuleRepository extends JpaRepository<Module, Long> {

    Optional<Module> findByCode(String code);
}