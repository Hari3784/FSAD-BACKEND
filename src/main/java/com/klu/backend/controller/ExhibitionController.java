package com.klu.backend.controller;

import com.klu.backend.dto.ExhibitionDTO;
import com.klu.backend.dto.ExhibitionResponseDTO;
import com.klu.backend.model.Artwork;
import com.klu.backend.model.Exhibition;
import com.klu.backend.model.User;
import com.klu.backend.repository.ArtworkRepository;
import com.klu.backend.repository.ExhibitionRepository;
import com.klu.backend.repository.UserRepository;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/exhibitions")
@CrossOrigin(origins = "http://localhost:5173")
@Tag(name = "Exhibitions", description = "Endpoints for managing virtual exhibitions")
public class ExhibitionController {

    @Autowired
    private ExhibitionRepository exhibitionRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ArtworkRepository artworkRepository;

    @Autowired
    private ModelMapper modelMapper;

    @PostMapping("/create")
    @Operation(summary = "Create a new exhibition", description = "Curates selected artworks into a new exhibition")
    public ResponseEntity<?> createExhibition(@RequestBody ExhibitionDTO exhibitionDTO) {
            
        Optional<User> curatorOpt = userRepository.findById(exhibitionDTO.getCuratorId());
        if (curatorOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Curator not found"));
        }
        
        List<Artwork> artworks = artworkRepository.findAllById(exhibitionDTO.getArtworkIds());
        
        Exhibition exhibition = new Exhibition();
        exhibition.setTitle(exhibitionDTO.getTitle());
        exhibition.setDescription(exhibitionDTO.getDescription());
        exhibition.setCurator(curatorOpt.get());
        exhibition.setArtworks(artworks);
        
        exhibitionRepository.save(exhibition);
        
        ExhibitionResponseDTO responseDTO = modelMapper.map(exhibition, ExhibitionResponseDTO.class);
        return ResponseEntity.ok(Map.of("message", "Exhibition created successfully", "exhibition", responseDTO));
    }

    @GetMapping
    @Operation(summary = "Get all exhibitions")
    public List<ExhibitionResponseDTO> getAllExhibitions() {
        return exhibitionRepository.findAll().stream()
                .map(exhibition -> modelMapper.map(exhibition, ExhibitionResponseDTO.class))
                .collect(Collectors.toList());
    }
}
