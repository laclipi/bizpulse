package com.bizpulse.sale.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.bizpulse.sale.Sale;
import com.bizpulse.sale.SaleStatus;

public interface SaleRepository extends JpaRepository<Sale, Long> {

        List<Sale> findAllByBusinessId(Long businessId);

        Optional<Sale> findByIdAndBusinessId(Long id, Long businessId);

        @Query("""
                        SELECT COALESCE(SUM(s.amount), 0)
                        FROM Sale s
                        WHERE s.business.id = :businessId
                          AND s.status = :status
                          AND s.saleDate BETWEEN :from AND :to
                        """)
        BigDecimal sumCompletedSales(
                        @Param("businessId") Long businessId,
                        @Param("status") SaleStatus status,
                        @Param("from") LocalDate from,
                        @Param("to") LocalDate to);

        @Query("""
                        SELECT COUNT(s)
                        FROM Sale s
                        WHERE s.business.id = :businessId
                          AND s.status = :status
                          AND s.saleDate BETWEEN :from AND :to
                        """)
        long countCompletedSales(
                        @Param("businessId") Long businessId,
                        @Param("status") SaleStatus status,
                        @Param("from") LocalDate from,
                        @Param("to") LocalDate to);

        @Query("""
                        SELECT s.saleDate, SUM(s.amount)
                        FROM Sale s
                        WHERE s.business.id = :businessId
                          AND s.status = :status
                          AND s.saleDate BETWEEN :from AND :to
                        GROUP BY s.saleDate
                        ORDER BY s.saleDate
                        """)
        List<Object[]> sumCompletedSalesByDate(
                        @Param("businessId") Long businessId,
                        @Param("status") SaleStatus status,
                        @Param("from") LocalDate from,
                        @Param("to") LocalDate to);

        @Query("""
                        SELECT YEAR(s.saleDate), MONTH(s.saleDate), SUM(s.amount), COUNT(s)
                        FROM Sale s
                        WHERE s.business.id = :businessId
                          AND s.status = :status
                          AND s.saleDate BETWEEN :from AND :to
                        GROUP BY YEAR(s.saleDate), MONTH(s.saleDate)
                        ORDER BY YEAR(s.saleDate), MONTH(s.saleDate)
                        """)
        List<Object[]> summarizeCompletedSalesByMonth(
                        @Param("businessId") Long businessId,
                        @Param("status") SaleStatus status,
                        @Param("from") LocalDate from,
                        @Param("to") LocalDate to);
}