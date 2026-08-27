# DB data extraction with RAG Pipeline

A Spring Boot service that reads Database, chunks and embeds the rows, stores vectors in Qdrant, and answers questions with a local Ollama model using retrieval-augmented generation (RAG).

## Technology stack

| Component       | Technology           |
| --------------- | -------------------- |
| Backend         | Spring Boot 4.0.8    |
| Java            | 17                   |
| AI framework    | Spring AI 2.0.1      |
| LLM             | Qwen 3 1.7B          |
| Embedding model | nomic-embed-text     |
| Database Store  | MySql                |
| Chunking        | TokenTextSplitter    |
| Vector DB       | Qdrant               |
| Retrieval       | Similarity Search    |
| Generation      | Qwen                 |

```
AI Model Info
====================
Spring AI 2.0.1
        │
        ├── Ollama
        │    ├── qwen3:1.7b
        │    └── nomic-embed-text
        │
        └── Qdrant
             └── Vector Store
```

## Ollama setup

Install [Ollama](https://ollama.com/), then pull the below models:

```bash
# Chat / generation model
ollama pull qwen3:1.7b

# Embedding model
ollama pull nomic-embed-text

# Confirm both models are available
ollama list
```

You can test the chat model from the terminal:

```bash
ollama run qwen3:1.7b
```

Ask questions to verify installation. Use `/bye` to exit.

## Run Qdrant with Docker

Spring AI's Qdrant integration uses the **gRPC** client, so port **6334** must be exposed.

```bash
docker run -p 6333:6333 -p 6334:6334 qdrant/qdrant
```

| Port | Use |
| ---- | --- |
| `6333` | HTTP API and dashboard |
| `6334` | gRPC API (required by Spring AI) |

- HTTP: [http://localhost:6333](http://localhost:6333)
- Dashboard: [http://localhost:6333/dashboard](http://localhost:6333/dashboard)

HTTP-only (dashboard / REST, not enough for this app):

```bash
docker run -p 6333:6333 qdrant/qdrant
```
