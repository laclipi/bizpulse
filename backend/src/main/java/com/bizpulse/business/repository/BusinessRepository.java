
package com.bizpulse.business.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bizpulse.business.Business;

public interface BusinessRepository extends JpaRepository<Business, Long> {
}
