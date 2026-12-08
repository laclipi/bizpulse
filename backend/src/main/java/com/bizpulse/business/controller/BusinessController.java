
package com.bizpulse.business.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.bizpulse.business.dto.BusinessResponse;
import com.bizpulse.business.service.BusinessService;

@RestController
@RequestMapping("/api/v1/businesses")
public class BusinessController {

    private final BusinessService businessService;

    public BusinessController(BusinessService businessService) {
        this.businessService = businessService;
    }

    @GetMapping("/{businessId}")
    @PreAuthorize("@businessAuthorization.isMember(#businessId)")
    public BusinessResponse findById(@PathVariable Long businessId) {
        return businessService.findById(businessId);
    }
}
