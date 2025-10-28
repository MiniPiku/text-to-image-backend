package org.minipiku.text2image.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.minipiku.text2image.dto.ImageGenerationRequest;
import org.minipiku.text2image.dto.ImageGenerationResponse;
import org.minipiku.text2image.entity.ImageGeneration;
import org.minipiku.text2image.service.ImageGenerationService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/images")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "http://localhost:3000")
public class ImageGenerationController {
    
    private final ImageGenerationService imageGenerationService;
    
    @PostMapping("/generate")
    public ResponseEntity<ImageGenerationResponse> generateImage(@Valid @RequestBody ImageGenerationRequest request) {
        log.info("Received image generation request: {}", request.getPrompt());
        
        try {
            ImageGenerationResponse response = imageGenerationService.generateImage(request);
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
        } catch (Exception e) {
            log.error("Error generating image", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ImageGenerationResponse> getGenerationById(@PathVariable Long id) {
        try {
            ImageGenerationResponse response = imageGenerationService.getGenerationById(id);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            log.error("Generation not found with id: {}", id);
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("Error retrieving generation", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping
    public ResponseEntity<Page<ImageGenerationResponse>> getAllGenerations(Pageable pageable) {
        try {
            Page<ImageGenerationResponse> responses = imageGenerationService.getAllGenerations(pageable);
            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            log.error("Error retrieving generations", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/status/{status}")
    public ResponseEntity<List<ImageGenerationResponse>> getGenerationsByStatus(
            @PathVariable ImageGeneration.GenerationStatus status) {
        try {
            List<ImageGenerationResponse> responses = imageGenerationService.getGenerationsByStatus(status);
            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            log.error("Error retrieving generations by status", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/search")
    public ResponseEntity<List<ImageGenerationResponse>> searchGenerationsByPrompt(
            @RequestParam String prompt) {
        try {
            List<ImageGenerationResponse> responses = imageGenerationService.searchGenerationsByPrompt(prompt);
            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            log.error("Error searching generations", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGeneration(@PathVariable Long id) {
        try {
            imageGenerationService.deleteGeneration(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.error("Generation not found with id: {}", id);
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("Error deleting generation", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @GetMapping(value = "/{id}/content", produces = "image/png")
    public ResponseEntity<byte[]> getImageContent(@PathVariable Long id) {
        ImageGenerationResponse gen = imageGenerationService.getGenerationById(id);
        if (gen.getImageBase64() == null) {
            return ResponseEntity.status(404).build();
        }
        byte[] bytes = java.util.Base64.getDecoder().decode(gen.getImageBase64());
        return ResponseEntity.ok(bytes);
    }
    
    @PostMapping("/cleanup")
    public ResponseEntity<Void> cleanupStaleGenerations() {
        try {
            imageGenerationService.cleanupStaleGenerations();
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            log.error("Error cleaning up stale generations", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> healthCheck() {
        Map<String, String> health = Map.of(
                "status", "UP",
                "service", "Image Generation Service",
                "model", "FLUX.1-Krea-dev"
        );
        return ResponseEntity.ok(health);
    }
}
