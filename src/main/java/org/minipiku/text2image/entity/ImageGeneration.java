package org.minipiku.text2image.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "image_generations")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ImageGeneration {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 1000)
    private String prompt;
    
    @Column(name = "negative_prompt", length = 1000)
    private String negativePrompt;
    
    @Column(name = "image_url")
    private String imageUrl;
    
    @Column(name = "image_base64", columnDefinition = "TEXT")
    private String imageBase64;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GenerationStatus status;
    
    @Column(name = "error_message")
    private String errorMessage;
    
    @Column(name = "generation_time_ms")
    private Long generationTimeMs;
    
    @Column(name = "model_used")
    private String modelUsed;
    
    @Column(name = "width")
    private Integer width;
    
    @Column(name = "height")
    private Integer height;
    
    @Column(name = "num_inference_steps")
    private Integer numInferenceSteps;
    
    @Column(name = "guidance_scale")
    private Double guidanceScale;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public enum GenerationStatus {
        PENDING,
        PROCESSING,
        COMPLETED,
        FAILED
    }
}
