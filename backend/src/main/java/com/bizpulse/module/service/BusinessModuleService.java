package com.bizpulse.module.service;

import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bizpulse.business.Business;
import com.bizpulse.common.exception.ResourceNotFoundException;
import com.bizpulse.module.BusinessModule;
import com.bizpulse.module.Module;
import com.bizpulse.module.dto.BusinessModuleResponse;
import com.bizpulse.module.repository.BusinessModuleRepository;
import com.bizpulse.module.repository.ModuleRepository;

@Service
public class BusinessModuleService {

        private static final Set<String> MVP_MODULES = Set.of(
                        "CUSTOMERS",
                        "SALES",
                        "EXPENSES",
                        "DASHBOARD");

        private final ModuleRepository moduleRepository;
        private final BusinessModuleRepository businessModuleRepository;

        public BusinessModuleService(
                        ModuleRepository moduleRepository,
                        BusinessModuleRepository businessModuleRepository) {
                this.moduleRepository = moduleRepository;
                this.businessModuleRepository = businessModuleRepository;
        }

        @Transactional
        public void initializeModules(Business business) {

                List<Module> modules = moduleRepository.findAll();

                List<BusinessModule> businessModules = modules.stream()
                                .map(module -> new BusinessModule(
                                                business,
                                                module,
                                                MVP_MODULES.contains(module.getCode())))
                                .toList();

                businessModuleRepository.saveAll(businessModules);
        }

        @Transactional(readOnly = true)
        public List<BusinessModuleResponse> findAllByBusinessId(Long businessId) {
                return businessModuleRepository.findAllByBusinessId(businessId).stream()
                                .map(this::toResponse)
                                .toList();
        }

        @Transactional
        public BusinessModuleResponse updateModuleStatus(
                        Long businessId,
                        String moduleCode,
                        boolean enabled) {

                BusinessModule businessModule = businessModuleRepository
                                .findByBusinessIdAndModuleCode(businessId, moduleCode)
                                .orElseThrow(() -> new ResourceNotFoundException(
                                                "Module not found for this business"));

                businessModule.updateEnabled(enabled);

                return toResponse(businessModule);
        }

        private BusinessModuleResponse toResponse(BusinessModule businessModule) {
                Module module = businessModule.getModule();

                return new BusinessModuleResponse(
                                businessModule.getId(),
                                module.getCode(),
                                module.getName(),
                                module.getDescription(),
                                businessModule.isEnabled(),
                                businessModule.getActivatedAt());
        }

}