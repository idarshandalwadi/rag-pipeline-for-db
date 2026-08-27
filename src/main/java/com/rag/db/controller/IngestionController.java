package com.rag.db.controller;

import com.rag.db.service.ProductIngestionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ingest")
@RequiredArgsConstructor
public class IngestionController {

    private final ProductIngestionService ingestionService;

    @GetMapping
    public String doIngestion() {

        ingestionService.ingestProducts();
        return "Data Ingestion Successfully from MySQL DB to Vector DB";
    }

}
