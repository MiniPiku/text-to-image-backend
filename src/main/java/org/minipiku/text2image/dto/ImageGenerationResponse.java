package org.minipiku.text2image.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.minipiku.text2image.entity.ImageGeneration;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImageGenerationResponse {
    
    private Long id;
    private String prompt;
    private String negativePrompt;
    private String imageUrl;
    private String imageBase64;
    private ImageGeneration.GenerationStatus status;
    private String errorMessage;
    private Long generationTimeMs;
    private String modelUsed;
    private Integer width;
    private Integer height;
    private Integer numInferenceSteps;
    private Double guidanceScale;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public static ImageGenerationResponse fromEntity(ImageGeneration entity) {
        return ImageGenerationResponse.builder()
                .id(entity.getId())
                .prompt(entity.getPrompt())
                .negativePrompt(entity.getNegativePrompt())
                .imageUrl(entity.getImageUrl())
                .imageBase64(entity.getImageBase64())
                .status(entity.getStatus())
                .errorMessage(entity.getErrorMessage())
                .generationTimeMs(entity.getGenerationTimeMs())
                .modelUsed(entity.getModelUsed())
                .width(entity.getWidth())
                .height(entity.getHeight())
                .numInferenceSteps(entity.getNumInferenceSteps())
                .guidanceScale(entity.getGuidanceScale())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
