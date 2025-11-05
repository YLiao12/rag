package com.example.rag.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Map;

@Data
public class DocumentRequest {
    
    @NotBlank(message = "文档内容不能为空")
    private String content;
    
    private Map<String, Object> metadata;
}

