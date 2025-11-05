package com.example.rag.controller;

import com.example.rag.dto.DocumentRequest;
import com.example.rag.dto.RagRequest;
import com.example.rag.dto.RagResponse;
import com.example.rag.service.RagService;
import jakarta.validation.Valid;
import org.springframework.ai.document.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/rag")
public class RagController {

    private final RagService ragService;

    @Autowired
    public RagController(RagService ragService) {
        this.ragService = ragService;
    }

    /**
     * RAG查询接口
     */
    @PostMapping("/query")
    public ResponseEntity<RagResponse> query(@Valid @RequestBody RagRequest request) {
        String answer = ragService.query(request.getQuery());
        
        RagResponse response = new RagResponse(
                answer,
                request.getQuery(),
                0 // 文档数量可以从服务层返回
        );
        
        return ResponseEntity.ok(response);
    }

    /**
     * 添加文档到向量存储
     */
    @PostMapping("/documents")
    public ResponseEntity<Map<String, String>> addDocument(@Valid @RequestBody DocumentRequest request) {
        ragService.addDocument(request.getContent(), request.getMetadata());
        
        return ResponseEntity.ok(Map.of("message", "文档添加成功"));
    }

    /**
     * 批量添加文档
     */
    @PostMapping("/documents/batch")
    public ResponseEntity<Map<String, String>> addDocuments(@RequestBody List<DocumentRequest> requests) {
        List<Document> documents = requests.stream()
                .map(req -> new Document(req.getContent(), req.getMetadata()))
                .toList();
        
        ragService.addDocuments(documents);
        
        return ResponseEntity.ok(Map.of("message", "批量文档添加成功", "count", String.valueOf(documents.size())));
    }

    /**
     * 健康检查接口
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP", "service", "RAG Application"));
    }
}

