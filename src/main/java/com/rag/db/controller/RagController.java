package com.rag.db.controller;

import com.rag.db.dto.RagResponse;
import com.rag.db.service.RagService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/rag")
@RequiredArgsConstructor
public class RagController {

    private final RagService ragService;

    @GetMapping("/ask")
    public RagResponse ask(@RequestParam String question) {

        String answer = ragService.ask(question);

        return new RagResponse(question, answer);
    }
}
