package org.minipiku.text2image.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.minipiku.text2image.dto.ImageGenerationRequest;
import org.minipiku.text2image.service.ImageGenerationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import org.junit.jupiter.api.Test;

@WebMvcTest(ImageGenerationController.class)
class ImageGenerationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ImageGenerationService imageGenerationService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testGenerateImage() throws Exception {
        ImageGenerationRequest request = ImageGenerationRequest.builder()
                .prompt("A beautiful sunset")
                .width(1024)
                .height(1024)
                .build();

        mockMvc.perform(post("/api/v1/images/generate")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isAccepted());
    }
}