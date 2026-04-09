package com.klu.backend.controller;

import com.klu.backend.dto.EmailRequestDTO;
import com.klu.backend.service.EmailService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/email")
@CrossOrigin("*")
@Tag(name = "Email", description = "Endpoints for manual email triggers")
public class EmailController {

    @Autowired
    private EmailService emailService;

    @PostMapping("/send")
    @Operation(summary = "Send an email", description = "Sends a custom email to a specific address")
    public ResponseEntity<String> sendEmail(@RequestBody EmailRequestDTO request) {
        String result = emailService.sendEmail(request.getTo(), request.getSubject(), request.getBody());
        return ResponseEntity.ok(result);
    }
}