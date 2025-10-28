package org.minipiku.text2image.repository;

import org.minipiku.text2image.entity.ImageGeneration;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ImageGenerationRepository extends JpaRepository<ImageGeneration, Long> {
    
    List<ImageGeneration> findByStatus(ImageGeneration.GenerationStatus status);
    
    Page<ImageGeneration> findByStatus(ImageGeneration.GenerationStatus status, Pageable pageable);
    
    List<ImageGeneration> findByPromptContainingIgnoreCase(String prompt);
    
    Page<ImageGeneration> findByPromptContainingIgnoreCase(String prompt, Pageable pageable);
    
    List<ImageGeneration> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    Page<ImageGeneration> findByCreatedAtBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);
    
    @Query("SELECT ig FROM ImageGeneration ig WHERE ig.status = :status AND ig.createdAt < :cutoffTime")
    List<ImageGeneration> findStaleGenerations(@Param("status") ImageGeneration.GenerationStatus status, 
                                             @Param("cutoffTime") LocalDateTime cutoffTime);
    
    long countByStatus(ImageGeneration.GenerationStatus status);
}

