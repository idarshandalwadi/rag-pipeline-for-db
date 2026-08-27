# DB data extraction with RAG Pipeline

A Spring Boot service that reads product rows from MySQL, converts them to text, embeds them with a local Ollama model, stores vectors in Qdrant, and answers questions with retrieval-augmented generation (RAG).

Structured tables cannot be searched by meaning. This project turns each product row into a text document, embeds that document, and retrieves the closest matches before asking the LLM.

```
MySQL (products)
    → read rows
    → convert row to text document
    → Ollama (nomic-embed-text) embeddings
    → Qdrant vector store
    → similarity search (top 5)
    → Ollama (qwen3:1.7b) generates the answer
```

```
Spring AI 2.0.1
        │
        ├── Ollama
        │    ├── qwen3:1.7b          (chat / generation)
        │    └── nomic-embed-text    (embeddings)
        │
        └── Qdrant
             └── collection: rag_with_db
```

## Technology stack

| Component       | Technology                        |
| --------------- | --------------------------------- |
| Backend         | Spring Boot 4.0.8                 |
| Java            | 17                                |
| Build           | Maven                             |
| AI framework    | Spring AI 2.0.1                   |
| Chat model      | Qwen 3 1.7B (`qwen3:1.7b`)        |
| Embedding model | `nomic-embed-text`                |
| Source database | MySQL (`rag_demo`)                |
| Schema / data   | Flyway migrations                 |
| Vector store    | Qdrant (gRPC on port `6334`)      |
| Retrieval       | Similarity search (`topK = 5`)    |

## Prerequisites

- Java 17+
- Maven 3.9+ (or use the included `./mvnw` wrapper)
- MySQL 8 running locally
- [Ollama](https://ollama.com/) with the models below
- Docker (for Qdrant)

## 1. MySQL setup

Create the database. Flyway creates tables and loads sample data on first application start.

```sql
CREATE DATABASE rag_demo;
```

Update credentials in `src/main/resources/application.properties` to match your local MySQL user:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/rag_demo
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
```

Sample catalog data includes products such as MacBook Air M3, Dell XPS 14, iPhone 16, and Sony WH-1000XM5. Only the **products** table is ingested into Qdrant. Customers, orders, and order items exist in MySQL but are not part of the RAG index.

## 2. Ollama setup

Install [Ollama](https://ollama.com/), then pull both models:

```bash
# Chat / generation model
ollama pull qwen3:1.7b

# Embedding model
ollama pull nomic-embed-text

# Confirm both models are available
ollama list
```

Smoke-test the chat model:

```bash
ollama run qwen3:1.7b
```

Ask a question to verify it works. Use `/bye` to exit.

Ollama must be running at `http://localhost:11434` before you start the app.

## 3. Run Qdrant with Docker

Spring AI's Qdrant integration uses the **gRPC** client, so port **6334** must be exposed. Port **6333** is optional (HTTP API and dashboard).

```bash
docker run -p 6333:6333 -p 6334:6334 qdrant/qdrant
```

| Port   | Use                                      |
| ------ | ---------------------------------------- |
| `6333` | HTTP API and dashboard                   |
| `6334` | gRPC API (required by Spring AI)         |

- HTTP: [http://localhost:6333](http://localhost:6333)
- Dashboard: [http://localhost:6333/dashboard](http://localhost:6333/dashboard)

HTTP-only is not enough for this app:

```bash
# Dashboard / REST only — Spring AI cannot connect
docker run -p 6333:6333 qdrant/qdrant
```

The app creates collection `rag_with_db` on startup (`spring.ai.vectorstore.qdrant.initialize-schema=true`).

## 4. Run the application

From the project root:

```bash
./mvnw spring-boot:run
```

The API listens on `http://localhost:8080`.

Startup needs MySQL, Ollama, and Qdrant all running. Flyway applies:

- `V1__create_tables.sql` — `customers`, `products`, `orders`, `order_items`
- `V2__insert_sample_data.sql` — sample rows

## Configuration

| Property | Default | Purpose |
| -------- | ------- | ------- |
| `spring.datasource.url` | `jdbc:mysql://localhost:3306/rag_demo` | MySQL connection |
| `spring.ai.ollama.base-url` | `http://localhost:11434` | Ollama server |
| `spring.ai.ollama.chat.model` | `qwen3:1.7b` | Generation model |
| `spring.ai.ollama.embedding.model` | `nomic-embed-text` | Embedding model |
| `spring.ai.vectorstore.qdrant.host` | `localhost` | Qdrant host |
| `spring.ai.vectorstore.qdrant.port` | `6334` | Qdrant gRPC port |
| `spring.ai.vectorstore.qdrant.collection-name` | `rag_with_db` | Vector collection |

The LLM is instructed to answer only from retrieved product context. If the answer is not in that context, it should say it does not have enough information.

## API

Ingest **before** asking RAG questions. An empty Qdrant collection returns no context.

### Ingest products from MySQL into Qdrant

Reads every product, turns each row into a text document (name, category, stock, description), embeds it, and stores it in Qdrant.

```bash
curl http://localhost:8080/api/ingest
```

Response:

```text
Data Ingestion Successfully from MySQL DB to Vector DB
```

Call this again after product data changes. Re-running adds documents again and can create duplicates.

### Ask a question (RAG)

Retrieves the 5 most similar product documents, then asks Qwen to answer using only that context.

```bash
curl "http://localhost:8080/api/rag/ask?question=Which%20laptop%20is%20good%20for%20developers"
```

Response:

```json
{
  "question": "Which laptop is good for developers",
  "answer": "..."
}
```

Example questions:

- `Which laptop is good for developers?`
- `Do you have noise cancelling headphones?`
- `What accessories do you sell?`
- `How many MacBook Air M3 units are in stock?`

### Chat with Ollama (no retrieval)

Sends the query straight to the chat model. Useful to confirm Ollama is up; answers are not grounded in the product catalog.

```bash
curl "http://localhost:8080/api/chat?query=Hello"
```

## How ingestion and RAG work

**Ingestion** (`GET /api/ingest`):

1. Load all rows from `products`.
2. Map each row to a Spring AI `Document` with text like:

   ```
   Product Name: MacBook Air M3
   Category: Laptop
   Stock: 15

   Description:
   Apple MacBook Air powered by the M3 chip...
   ```

3. Attach metadata (`productId`, `category`).
4. Embed the documents with `nomic-embed-text` and write them to Qdrant.

**Query** (`GET /api/rag/ask`):

1. Embed the question.
2. Similarity-search Qdrant for the top 5 documents.
3. Build a prompt with that context plus the question.
4. Generate an answer with `qwen3:1.7b`.

## Project layout

```
src/main/java/com/rag/db/
├── DbApplication.java
├── config/AppConfig.java              # ChatClient bean
├── controller/
│   ├── IngestionController.java       # GET /api/ingest
│   ├── RagController.java             # GET /api/rag/ask
│   └── OllamaController.java          # GET /api/chat
├── dto/RagResponse.java
├── entity/                            # JPA: Product, Customer, Order, OrderItem
├── repository/ProductRepository.java
└── service/
    ├── ProductIngestionService.java   # MySQL → Qdrant
    └── RagService.java                # retrieve + generate

src/main/resources/
├── application.properties
└── db/migration/                      # Flyway SQL
```

## Typical first run

1. Start MySQL and create database `rag_demo`.
2. Set datasource credentials in `application.properties`.
3. Start Ollama and confirm `qwen3:1.7b` and `nomic-embed-text` are listed.
4. Start Qdrant with ports `6333` and `6334`.
5. Run `./mvnw spring-boot:run`.
6. Call `GET /api/ingest`.
7. Call `GET /api/rag/ask?question=...`.
