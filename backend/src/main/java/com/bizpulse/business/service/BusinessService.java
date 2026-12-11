
package com.bizpulse.business.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bizpulse.business.Business;
import com.bizpulse.business.dto.BusinessResponse;
import com.bizpulse.business.repository.BusinessRepository;
import com.bizpulse.common.exception.ResourceNotFoundException;

@Service
public class BusinessService {

    private final BusinessRepository businessRepository;

    public BusinessService(BusinessRepository businessRepository) {
        this.businessRepository = businessRepository;
    }

    @Transactional(readOnly = true)
    public BusinessResponse findById(Long businessId) {
        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));

        return new BusinessResponse(
                business.getId(),
                business.getName());
    }

    @Transactional
    public BusinessResponse updateBusiness(Long businessId, String name) {
        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));

        business.updateName(name);

        Business updatedBusiness = businessRepository.save(business);

        return new BusinessResponse(
                updatedBusiness.getId(),
                updatedBusiness.getName());
    }
}
