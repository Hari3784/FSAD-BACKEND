package com.klu.backend.controller;

import com.klu.backend.dto.OrderDTO;
import com.klu.backend.dto.OrderResponseDTO;
import com.klu.backend.model.Order;
import com.klu.backend.model.User;
import com.klu.backend.model.Artwork;
import com.klu.backend.repository.OrderRepository;
import com.klu.backend.repository.UserRepository;
import com.klu.backend.repository.ArtworkRepository;
import com.klu.backend.service.EmailService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "http://localhost:5173")
@Tag(name = "Orders", description = "Endpoints for placing and viewing orders")
public class OrderController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ArtworkRepository artworkRepository;
    
    @Autowired
    private EmailService emailService;

    @Autowired
    private ModelMapper modelMapper;

    @PostMapping("/place")
    @Operation(summary = "Place a new order", description = "Saves order in database and sends confirmation email")
    public ResponseEntity<?> placeOrder(@RequestBody OrderDTO orderDTO) {
        
        Optional<User> visitorOpt = userRepository.findById(orderDTO.getVisitorId());
        Optional<Artwork> artworkOpt = artworkRepository.findById(orderDTO.getArtworkId());
        
        if (visitorOpt.isEmpty() || artworkOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Visitor or Artwork not found"));
        }
        
        User visitor = visitorOpt.get();
        Artwork artwork = artworkOpt.get();
        
        Order order = new Order();
        order.setVisitor(visitor);
        order.setArtwork(artwork);
        order.setOrderDate(LocalDateTime.now());
        order.setAmount(artwork.getPrice());
        order.setStatus("CONFIRMED");
        
        orderRepository.save(order);
        
        // Send email confirmation
        emailService.sendOrderConfirmationEmail(
            visitor.getEmail(),
            visitor.getName(),
            artwork.getTitle(),
            order.getAmount()
        );

        OrderResponseDTO responseDTO = modelMapper.map(order, OrderResponseDTO.class);
        return ResponseEntity.ok(Map.of("message", "Order placed successfully", "order", responseDTO));
    }

    @GetMapping
    @Operation(summary = "Get all orders", description = "Returns a list of all successful purchases")
    public List<OrderResponseDTO> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(order -> modelMapper.map(order, OrderResponseDTO.class))
                .collect(Collectors.toList());
    }
}
