package com.tdm.tdm2.repository;

import com.tdm.tdm2.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, UUID> {

    // Finds all customers belonging to a specific dataset
    List<Customer> findByDatasetId(UUID datasetId);

    // Subsetting helper: find customers in a specific state with a minimum credit score
    List<Customer> findByDatasetIdAndStateAndCreditScoreGreaterThanEqual(
            UUID datasetId,
            String state,
            int minCreditScore
    );
}
