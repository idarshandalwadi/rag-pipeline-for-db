package com.rag.db.service;

import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RagService {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    @Value("llm_behaviour_instruction")
    private String llmInstruction;      // Do not use final here

    public String ask(String question) {

        // Build search request to search inside a Vector DB.
        SearchRequest searchRequest = SearchRequest.builder()
                .query(question).topK(5).build();

        // Get chunks/documents from the DB.
        List<Document> documents = vectorStore.similaritySearch(searchRequest);

        String context = documents.stream().map(Document::getText)
                .collect(Collectors.joining("\n\n"));

        String prompt = """
                Answer the question using only the provided context.
                
                Context:
                %s
                Question:
                %s
                If the answer cannot be found in the context,
                say that you don't have enough information.
                """.formatted(context, question);

        // system() → "How should you behave?"
        // user() → "What do I want you to do?"
        return  chatClient.prompt().system(llmInstruction)
                .user(prompt).call().content();
    }
}
