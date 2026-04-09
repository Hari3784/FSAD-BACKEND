package com.klu.backend.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class OrderResponseDTO {
    private Long id;
    private UserDTO visitor;
    private ArtworkDTO artwork;
    private LocalDateTime orderDate;
    private double amount;
    private String status;
}
