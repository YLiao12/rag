package com.example.rag.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RagResponse {
    
    private String answer;
    
    private String query;
    
    private Integer documentCount;
    
    private Long timestamp;
    
    public RagResponse(String answer, String query, Integer documentCount) {
        this.answer = answer;
        this.query = query;
        this.documentCount = documentCount;
        this.timestamp = System.currentTimeMillis();
    }
}

