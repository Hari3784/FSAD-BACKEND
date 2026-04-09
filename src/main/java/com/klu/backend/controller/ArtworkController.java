package com.klu.backend.controller;

import com.klu.backend.dto.ArtworkDTO;
import com.klu.backend.model.Artwork;
import com.klu.backend.model.User;
import com.klu.backend.repository.ArtworkRepository;
import com.klu.backend.repository.UserRepository;
import com.klu.backend.service.EmailService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/artworks")
@CrossOrigin(origins = "http://localhost:5173")
@Tag(name = "Artworks", description = "Endpoints for managing and viewing artwork submissions")
public class ArtworkController {

    @Autowired
    private ArtworkRepository artworkRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    private ModelMapper modelMapper;

    @PostMapping(value = "/upload", consumes = org.springframework.http.MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a new artwork", description = "Uploads artwork image and saves details for approval")
    public ResponseEntity<?> uploadArtwork(
            @RequestParam(value = "title", required = false) String title,
            @RequestParam(value = "price", required = false) String priceStr,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "culture", required = false) String culture,
            @RequestParam(value = "period", required = false) String period,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "historicalInfo", required = false) String historicalInfo,
            @RequestParam(value = "artist", required = false) String artist,
            @RequestParam(value = "downloadable", required = false, defaultValue = "false") boolean downloadable,
            @RequestParam(value = "image", required = false) MultipartFile file
    ) {
        try {
            if (title == null || title.trim().isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Title is required"));
            }

            Artwork art = new Artwork();
            art.setTitle(title);
            
            double price = 0;
            if (priceStr != null && !priceStr.trim().isEmpty()) {
                try {
                    price = Double.parseDouble(priceStr);
                } catch (NumberFormatException e) {
                    System.out.println("Warning: Invalid price format: " + priceStr);
                }
            }
            art.setPrice(price);
            
            art.setCategory(category);
            art.setCulture(culture);
            art.setPeriod(period);
            art.setDescription(description);
            art.setHistoricalInfo(historicalInfo);
            art.setArtist(artist);
            art.setStatus("pending");
            art.setDownloadable(downloadable);

            if (file != null && !file.isEmpty()) {
                String uploadDir = new java.io.File("uploads").getAbsolutePath();
                java.nio.file.Path targetPath = java.nio.file.Paths.get(uploadDir).toAbsolutePath().normalize();
                
                if (!java.nio.file.Files.exists(targetPath)) {
                    java.nio.file.Files.createDirectories(targetPath);
                }

                String original = file.getOriginalFilename();
                if (original != null) {
                    original = original.replaceAll("[^a-zA-Z0-9\\.\\-]", "_");
                } else {
                    original = "image.jpg";
                }
                
                String fileName = System.currentTimeMillis() + "_" + original;
                java.nio.file.Path targetFile = targetPath.resolve(fileName);
                java.nio.file.Files.copy(file.getInputStream(), targetFile, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                
                art.setImage(fileName);
            }

            Artwork saved = artworkRepository.save(art);
            return ResponseEntity.ok(modelMapper.map(saved, ArtworkDTO.class));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                .body(Map.of("message", "Server error during upload: " + e.getMessage()));
        }
    }

    @GetMapping
    @Operation(summary = "Get all artworks")
    public List<ArtworkDTO> getAllArtworks() {
        return artworkRepository.findAll().stream()
                .map(art -> modelMapper.map(art, ArtworkDTO.class))
                .collect(Collectors.toList());
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update artwork status", description = "Used by admin to approve or reject artwork")
    public ResponseEntity<?> updateArtwork(@PathVariable Long id, @RequestBody ArtworkDTO artworkDetails) {
        Optional<Artwork> artworkOptional = artworkRepository.findById(id);
        
        if (artworkOptional.isPresent()) {
            Artwork art = artworkOptional.get();
            String oldStatus = art.getStatus();
            art.setStatus(artworkDetails.getStatus());
            Artwork saved = artworkRepository.save(art);

            if ("approved".equalsIgnoreCase(saved.getStatus()) && !"approved".equalsIgnoreCase(oldStatus)) {
                User artistUser = userRepository.findByName(saved.getArtist());
                if (artistUser != null && artistUser.getEmail() != null) {
                    emailService.sendEmail(
                        artistUser.getEmail(),
                        "Artwork Approved - " + saved.getTitle(),
                        "Dear " + artistUser.getName() + ",\n\nYour artwork '" + saved.getTitle() + "' has been approved and is now visible in the gallery."
                    );
                }
            }

            return ResponseEntity.ok(modelMapper.map(saved, ArtworkDTO.class));
        } else {
            return ResponseEntity.status(404)
                .body(Map.of("message", "Artwork not found (ID: " + id + ")"));
        }
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete artwork")
    public ResponseEntity<?> deleteArtwork(@PathVariable Long id) {
        artworkRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("message", "Artwork deleted successfully"));
    }
}