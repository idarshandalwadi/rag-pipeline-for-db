package com.rag.db.dto;

/**
 * Created Record to return as a RAG response.
 * @param question - User's question
 * @param answer - answer received from the LLM
 */
public record RagResponse(
        String question,
        String answer
) {
}