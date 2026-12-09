
package com.bizpulse.sale.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bizpulse.business.Business;
import com.bizpulse.business.repository.BusinessRepository;
import com.bizpulse.common.exception.ResourceNotFoundException;
import com.bizpulse.customer.Customer;
import com.bizpulse.customer.repository.CustomerRepository;
import com.bizpulse.sale.Sale;
import com.bizpulse.sale.dto.CreateSaleRequest;
import com.bizpulse.sale.dto.SaleResponse;
import com.bizpulse.sale.repository.SaleRepository;
import com.bizpulse.tenant.BusinessContext;

@Service
public class SaleService {

    private final SaleRepository saleRepository;
    private final BusinessRepository businessRepository;
    private final CustomerRepository customerRepository;

    public SaleService(
            SaleRepository saleRepository,
            BusinessRepository businessRepository,
            CustomerRepository customerRepository) {
        this.saleRepository = saleRepository;
        this.businessRepository = businessRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional
    public SaleResponse create(CreateSaleRequest request) {
        Long businessId = getActiveBusinessId();

        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));

        Customer customer = null;

        // Si se proporciona un cliente, debe pertenecer a la empresa activa.
        if (request.customerId() != null) {
            customer = customerRepository
                    .findByIdAndBusinessId(request.customerId(), businessId)
                    .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));
        }

        Sale sale = new Sale(
                business,
                customer,
                request.amount(),
                request.saleDate());

        return SaleResponse.from(saleRepository.save(sale));
    }

    @Transactional(readOnly = true)
    public List<SaleResponse> findAll() {
        Long businessId = getActiveBusinessId();

        return saleRepository.findAllByBusinessId(businessId)
                .stream()
                .map(SaleResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public SaleResponse findById(Long saleId) {
        Long businessId = getActiveBusinessId();

        Sale sale = saleRepository
                .findByIdAndBusinessId(saleId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found"));

        return SaleResponse.from(sale);
    }

    @Transactional
    public SaleResponse cancel(Long saleId) {
        Long businessId = getActiveBusinessId();

        Sale sale = saleRepository
                .findByIdAndBusinessId(saleId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Sale not found"));

        sale.cancel();

        return SaleResponse.from(saleRepository.save(sale));
    }

    private Long getActiveBusinessId() {
        BusinessContext.BusinessContextData context = BusinessContext.get();

        if (context == null) {
            throw new IllegalStateException("No active business context");
        }

        return context.businessId();
    }
}
