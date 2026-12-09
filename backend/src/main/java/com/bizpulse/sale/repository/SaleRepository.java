
package com.bizpulse.sale.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bizpulse.sale.Sale;

public interface SaleRepository extends JpaRepository<Sale, Long> {

    List<Sale> findAllByBusinessId(Long businessId);

    Optional<Sale> findByIdAndBusinessId(Long id, Long businessId);
}
