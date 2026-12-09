
package com.bizpulse.sale.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import com.bizpulse.sale.Sale;
import com.bizpulse.sale.SaleStatus;

public record SaleResponse(
        Long id,
        Long customerId,
        String customerName,
        BigDecimal amount,
        LocalDate saleDate,
        SaleStatus status,
        LocalDateTime createdAt) {

    public static SaleResponse from(Sale sale) {

        Long customerId = sale.getCustomer() != null
                ? sale.getCustomer().getId()
                : null;

        String customerName = sale.getCustomer() != null
                ? sale.getCustomer().getName() + " "
                        + (sale.getCustomer().getSurname() != null
                                ? sale.getCustomer().getSurname()
                                : "")
                : null;

        return new SaleResponse(
                sale.getId(),
                customerId,
                customerName != null ? customerName.trim() : null,
                sale.getAmount(),
                sale.getSaleDate(),
                sale.getStatus(),
                sale.getCreatedAt());
    }
}
