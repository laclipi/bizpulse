
package com.bizpulse.customer.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bizpulse.business.Business;
import com.bizpulse.business.repository.BusinessRepository;
import com.bizpulse.common.exception.ResourceNotFoundException;
import com.bizpulse.customer.Customer;
import com.bizpulse.customer.dto.CreateCustomerRequest;
import com.bizpulse.customer.dto.CustomerResponse;
import com.bizpulse.customer.dto.UpdateCustomerRequest;
import com.bizpulse.customer.repository.CustomerRepository;
import com.bizpulse.tenant.BusinessContext;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final BusinessRepository businessRepository;

    public CustomerService(
            CustomerRepository customerRepository,
            BusinessRepository businessRepository) {
        this.customerRepository = customerRepository;
        this.businessRepository = businessRepository;
    }

    @Transactional
    public CustomerResponse create(CreateCustomerRequest request) {
        Long businessId = getActiveBusinessId();

        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Business not found"));

        Customer customer = new Customer(
                business,
                request.name(),
                request.surname(),
                request.email(),
                request.phone(),
                request.address(),
                request.taxId(),
                request.notes());

        return toResponse(customerRepository.save(customer));
    }

    @Transactional
    public CustomerResponse update(Long customerId, UpdateCustomerRequest request) {
        Long businessId = getActiveBusinessId();

        Customer customer = customerRepository
                .findByIdAndBusinessId(customerId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        customer.update(
                request.name(),
                request.surname(),
                request.email(),
                request.phone(),
                request.address(),
                request.taxId(),
                request.notes());

        return toResponse(customer);
    }

    @Transactional
    public void delete(Long customerId) {
        Long businessId = getActiveBusinessId();

        Customer customer = customerRepository
                .findByIdAndBusinessId(customerId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        customerRepository.delete(customer);
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> findAll() {
        Long businessId = getActiveBusinessId();

        return customerRepository.findAllByBusinessId(businessId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CustomerResponse findById(Long customerId) {
        Long businessId = getActiveBusinessId();

        Customer customer = customerRepository
                .findByIdAndBusinessId(customerId, businessId)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found"));

        return toResponse(customer);
    }

    private Long getActiveBusinessId() {
        BusinessContext.BusinessContextData context = BusinessContext.get();

        if (context == null) {
            throw new IllegalStateException("No active business context");
        }

        return context.businessId();
    }

    private CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getBusiness().getId(),
                customer.getName(),
                customer.getSurname(),
                customer.getEmail(),
                customer.getPhone(),
                customer.getAddress(),
                customer.getTaxId(),
                customer.getNotes(),
                customer.getCreatedAt(),
                customer.getUpdatedAt());
    }
}
