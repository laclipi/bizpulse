
package com.bizpulse.sale.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.bizpulse.sale.dto.CreateSaleRequest;
import com.bizpulse.sale.dto.SaleResponse;
import com.bizpulse.sale.service.SaleService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/sales")
public class SaleController {

    private final SaleService saleService;

    public SaleController(SaleService saleService) {
        this.saleService = saleService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SaleResponse create(@Valid @RequestBody CreateSaleRequest request) {
        return saleService.create(request);
    }

    @GetMapping
    public List<SaleResponse> findAll() {
        return saleService.findAll();
    }

    @GetMapping("/{saleId}")
    public SaleResponse findById(@PathVariable Long saleId) {
        return saleService.findById(saleId);
    }

    @PatchMapping("/{saleId}/cancel")
    public SaleResponse cancel(@PathVariable Long saleId) {
        return saleService.cancel(saleId);
    }
}
