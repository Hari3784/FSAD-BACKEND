package com.klu.backend.dto;

import lombok.Data;
import java.util.List;

@Data
public class ExhibitionResponseDTO {
    private Long id;
    private String title;
    private String description;
    private UserDTO curator;
    private List<ArtworkDTO> artworks;
}
