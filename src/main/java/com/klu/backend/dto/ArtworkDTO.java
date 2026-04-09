package com.klu.backend.dto;

import lombok.Data;

@Data
public class ArtworkDTO {
    private Long id;
    private String title;
    private String description;
    private double price;
    private String image;
    private String category;
    private String culture;
    private String period;
    private String historicalInfo;
    private String artist;
    private String status;
    private boolean downloadable;
}
