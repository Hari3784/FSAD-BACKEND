package com.klu.backend.config;

import com.klu.backend.model.Artwork;
import com.klu.backend.repository.ArtworkRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.ArrayList;
import java.util.List;

@Configuration
public class DataInitializer {

    @Autowired
    private ArtworkRepository artworkRepository;

    @Bean
    public CommandLineRunner initData() {
        return args -> {
            if (artworkRepository.count() == 0) {
                System.out.println("No artworks found in database. Seeding initial data...");
                
                List<Artwork> seedData = new ArrayList<>();
                
                // Add first few items from artworksData.js for testing
                seedData.add(createArtwork(1L, "Temple Dawn", "Aarav Iyer", "Indian", "Painting", 28500.0, "https://images.unsplash.com/photo-1547891654-e66ed7ebb968?auto=format&fit=crop&w=1000&q=80"));
                seedData.add(createArtwork(2L, "Kyoto Monsoon", "Mei Tanaka", "Japanese", "Digital Art", 32400.0, "https://images.unsplash.com/photo-1577083165633-14ebcdb0f658?auto=format&fit=crop&w=1000&q=80"));
                seedData.add(createArtwork(3L, "Nomad Echoes", "Laila Ben Youssef", "North African", "Photography", 21900.0, "https://images.unsplash.com/photo-1545239351-1141bd82e8a6?auto=format&fit=crop&w=1000&q=80"));
                seedData.add(createArtwork(4L, "Bronze Chronicle", "Lucas Moretti", "Italian", "Sculpture", 74800.0, "https://images.unsplash.com/photo-1460661419201-fd4cecdf8a8b?auto=format&fit=crop&w=1000&q=80"));
                
                artworkRepository.saveAll(seedData);
                System.out.println("Seeded " + seedData.size() + " artworks into the database.");
            }
        };
    }

    private Artwork createArtwork(Long id, String title, String artist, String culture, String category, Double price, String image) {
        Artwork art = new Artwork();
        art.setTitle(title);
        art.setArtist(artist);
        art.setCulture(culture);
        art.setCategory(category);
        art.setPrice(price);
        art.setImage(image);
        art.setStatus("pending"); // Setting initial seeds as pending so they show up for approval in demo
        return art;
    }
}
