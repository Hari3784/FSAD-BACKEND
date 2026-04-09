package com.klu.backend.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.klu.backend.model.Artwork;

public interface ArtworkRepository extends JpaRepository<Artwork, Long> {
}