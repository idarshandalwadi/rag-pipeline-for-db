package com.rag.db.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class OllamaController {

    private final ChatClient chatClient;

    @GetMapping
    public String chatWithOllama(@RequestParam String query) {

        return chatClient.prompt(query).call().content();
    }

}
