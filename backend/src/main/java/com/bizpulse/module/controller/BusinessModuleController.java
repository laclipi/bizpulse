package com.bizpulse.module.controller;

import java.util.List;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bizpulse.module.dto.BusinessModuleResponse;
import com.bizpulse.module.service.BusinessModuleService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

@RestController
@RequestMapping("/api/v1/businesses/{businessId}/modules")
public class BusinessModuleController {

    private final BusinessModuleService businessModuleService;

    public BusinessModuleController(BusinessModuleService businessModuleService) {
        this.businessModuleService = businessModuleService;
    }

    @GetMapping
    @PreAuthorize("@businessAuthorization.isMember(#businessId)")
    public List<BusinessModuleResponse> findAll(@PathVariable Long businessId) {
        return businessModuleService.findAllByBusinessId(businessId);
    }

    @PatchMapping("/{moduleCode}")
    @PreAuthorize("@businessAuthorization.isOwner(#businessId)")
    public BusinessModuleResponse updateStatus(
            @PathVariable Long businessId,
            @PathVariable String moduleCode,
            @Valid @RequestBody UpdateModuleStatusRequest request) {

        return businessModuleService.updateModuleStatus(
                businessId,
                moduleCode,
                request.enabled());
    }

    public record UpdateModuleStatusRequest(@NotNull Boolean enabled) {
    }
}