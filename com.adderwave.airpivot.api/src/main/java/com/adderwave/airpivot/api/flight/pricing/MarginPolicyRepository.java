package com.adderwave.airpivot.api.flight.pricing;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MarginPolicyRepository extends JpaRepository<MarginPolicy, String>{
	
	List<MarginPolicy> findAllByOrderByAirlineNameAsc();
}
