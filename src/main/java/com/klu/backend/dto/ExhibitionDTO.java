package com.klu.backend.dto;

import lombok.Data;
import java.util.List;

@Data
public class ExhibitionDTO {
    private String title;
    private String description;
    private Long curatorId;
    private List<Long> artworkIds;
}
