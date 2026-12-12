package com.tdm.tdm2.repository;

import com.tdm.tdm2.entity.Dataset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface DatasetRepository extends JpaRepository<Dataset, UUID> {

    // Finds all datasets ordered newest first
    List<Dataset> findAllByOrderByCreatedAtDesc();
}
