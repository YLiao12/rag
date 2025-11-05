package com.example.rag.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class RagRequest {
    
    @NotBlank(message = "查询内容不能为空")
    private String query;
    
    private Integer topK;
    
    private Double similarityThreshold;
}

