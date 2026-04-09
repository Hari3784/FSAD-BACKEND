package com.klu.backend.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Data
public class Artwork {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private double price;
    private String image;
    
    private String category;
    private String culture;
    private String period;
    
    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(columnDefinition = "TEXT")
    private String historicalInfo;
    
    private String artist;
    private String status;
    
    @Column(nullable = false, columnDefinition = "boolean default false")
    private boolean downloadable = false;
}