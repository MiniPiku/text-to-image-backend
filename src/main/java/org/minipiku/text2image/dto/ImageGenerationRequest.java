package org.minipiku.text2image.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImageGenerationRequest {
    
    @NotBlank(message = "Prompt is required")
    @Size(max = 1000, message = "Prompt must not exceed 1000 characters")
    private String prompt;
    
    @Size(max = 1000, message = "Negative prompt must not exceed 1000 characters")
    private String negativePrompt;
    
    @Positive(message = "Width must be positive")
    private Integer width = 1024;
    
    @Positive(message = "Height must be positive")
    private Integer height = 1024;
    
    @Positive(message = "Number of inference steps must be positive")
    private Integer numInferenceSteps = 20;
    
    @Positive(message = "Guidance scale must be positive")
    private Double guidanceScale = 3.5;
    
    private Boolean returnBase64 = false;
}
