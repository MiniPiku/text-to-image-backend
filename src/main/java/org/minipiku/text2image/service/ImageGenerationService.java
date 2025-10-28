package org.minipiku.text2image.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.minipiku.text2image.config.HuggingFaceConfig;
import org.minipiku.text2image.dto.ImageGenerationRequest;
import org.minipiku.text2image.dto.ImageGenerationResponse;
import org.minipiku.text2image.entity.ImageGeneration;
import org.minipiku.text2image.repository.ImageGenerationRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ImageGenerationService {
    
    private final ImageGenerationRepository repository;
    private final WebClient huggingFaceWebClient;
    private final HuggingFaceConfig huggingFaceConfig;
    
    public ImageGenerationResponse generateImage(ImageGenerationRequest request) {
        log.info("Starting image generation for prompt: {}", request.getPrompt());
        
        // Create initial record
        ImageGeneration generation = ImageGeneration.builder()
                .prompt(request.getPrompt())
                .negativePrompt(request.getNegativePrompt())
                .status(ImageGeneration.GenerationStatus.PENDING)
                //.modelUsed(huggingFaceConfig.getModel())
                .width(request.getWidth())
                .height(request.getHeight())
                .numInferenceSteps(request.getNumInferenceSteps())
                .guidanceScale(request.getGuidanceScale())
                .build();
        
        generation = repository.save(generation);
        
        // Process asynchronously
        ImageGeneration finalGeneration = generation;
        CompletableFuture.runAsync(() -> processImageGeneration(finalGeneration.getId(), request));
        
        return ImageGenerationResponse.fromEntity(generation);
    }
    
    private void processImageGeneration(Long generationId, ImageGenerationRequest request) {
        try {
            ImageGeneration generation = repository.findById(generationId)
                    .orElseThrow(() -> new RuntimeException("Generation not found"));
            
            // Update status to processing
            generation.setStatus(ImageGeneration.GenerationStatus.PROCESSING);
            repository.save(generation);
            
            long startTime = System.currentTimeMillis();
            
            // Prepare request payload for HuggingFace API
            Map<String, Object> payload = new HashMap<>();
            payload.put("inputs", request.getPrompt());
            
            Map<String, Object> parameters = new HashMap<>();
            parameters.put("negative_prompt", request.getNegativePrompt());
            parameters.put("width", request.getWidth());
            parameters.put("height", request.getHeight());
            parameters.put("num_inference_steps", request.getNumInferenceSteps());
            parameters.put("guidance_scale", request.getGuidanceScale());
            payload.put("parameters", parameters);
            
            log.info("Sending request to HuggingFace API: {}", payload);
            
            // Call HuggingFace API
            byte[] imageBytes = huggingFaceWebClient
                    .post()
                    .bodyValue(payload)
                    .retrieve()
                    .onStatus(status -> status.value() >= 400, clientResponse ->
                            clientResponse.bodyToMono(String.class).map(body ->
                                    new RuntimeException("HuggingFace error (" + clientResponse.statusCode() + "): " + body)
                            )
                    )
                    .bodyToMono(byte[].class)
                    .block();
            
            long endTime = System.currentTimeMillis();
            long generationTime = endTime - startTime;
            
            if (imageBytes != null && imageBytes.length > 0) {
                // Convert to base64 if requested
                String base64Image = null;
                if (request.getReturnBase64()) {
                    base64Image = Base64.getEncoder().encodeToString(imageBytes);
                }
                
                // Update generation record
                generation.setStatus(ImageGeneration.GenerationStatus.COMPLETED);
                generation.setImageBase64(base64Image);
                generation.setGenerationTimeMs(generationTime);
                generation.setErrorMessage(null);
                
                log.info("Image generation completed successfully in {}ms", generationTime);
            } else {
                throw new RuntimeException("Empty response from HuggingFace API");
            }
            
            repository.save(generation);
            
        } catch (WebClientResponseException e) {
            log.error("HuggingFace API error: {}", e.getResponseBodyAsString(), e);
            handleGenerationError(generationId, "API Error: " + e.getResponseBodyAsString());
        } catch (Exception e) {
            log.error("Error during image generation", e);
            handleGenerationError(generationId, "Generation failed: " + e.getMessage());
        }
    }
    
    private void handleGenerationError(Long generationId, String errorMessage) {
        try {
            ImageGeneration generation = repository.findById(generationId)
                    .orElseThrow(() -> new RuntimeException("Generation not found"));
            
            generation.setStatus(ImageGeneration.GenerationStatus.FAILED);
            generation.setErrorMessage(errorMessage);
            
            repository.save(generation);
        } catch (Exception e) {
            log.error("Error updating failed generation", e);
        }
    }
    
    @Transactional(readOnly = true)
    public ImageGenerationResponse getGenerationById(Long id) {
        ImageGeneration generation = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Generation not found with id: " + id));
        
        return ImageGenerationResponse.fromEntity(generation);
    }
    
    @Transactional(readOnly = true)
    public Page<ImageGenerationResponse> getAllGenerations(Pageable pageable) {
        return repository.findAll(pageable)
                .map(ImageGenerationResponse::fromEntity);
    }
    
    @Transactional(readOnly = true)
    public List<ImageGenerationResponse> getGenerationsByStatus(ImageGeneration.GenerationStatus status) {
        return repository.findByStatus(status)
                .stream()
                .map(ImageGenerationResponse::fromEntity)
                .toList();
    }
    
    @Transactional(readOnly = true)
    public List<ImageGenerationResponse> searchGenerationsByPrompt(String prompt) {
        return repository.findByPromptContainingIgnoreCase(prompt)
                .stream()
                .map(ImageGenerationResponse::fromEntity)
                .toList();
    }
    
    public void deleteGeneration(Long id) {
        if (!repository.existsById(id)) {
            throw new RuntimeException("Generation not found with id: " + id);
        }
        repository.deleteById(id);
        log.info("Deleted generation with id: {}", id);
    }
    
    public void cleanupStaleGenerations() {
        LocalDateTime cutoffTime = LocalDateTime.now().minusHours(24);
        List<ImageGeneration> staleGenerations = repository.findStaleGenerations(
                ImageGeneration.GenerationStatus.PROCESSING, cutoffTime);
        
        for (ImageGeneration generation : staleGenerations) {
            generation.setStatus(ImageGeneration.GenerationStatus.FAILED);
            generation.setErrorMessage("Generation timed out");
        }
        
        repository.saveAll(staleGenerations);
        log.info("Cleaned up {} stale generations", staleGenerations.size());
    }
}
