package com.klu.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.klu.backend.model.Exhibition;

public interface ExhibitionRepository extends JpaRepository<Exhibition, Long> {
}
