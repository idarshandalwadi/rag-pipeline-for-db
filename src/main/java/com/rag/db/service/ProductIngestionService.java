package com.rag.db.service;

import com.rag.db.entity.Product;
import com.rag.db.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
// Used to ingest DB records into Vector DB
public class ProductIngestionService {

    private final ProductRepository productRepository;
    private final VectorStore vectorStore;

    /**
     * Ingest product records from MySql DB to Vector DB.
     */
    public void ingestProducts() {

        List<Product> products = productRepository.findAll();

        // Convert Product → Document
        List<Document> documents = products.stream().map(this::toDocument).toList();

        // Send Documents → VectorStore
        vectorStore.add(documents);
    }

    /**
     * Convert DB record into Document / chunk
     * @param product - A DB product / record
     * @return - a Chunk / Document
     */
    private Document toDocument(Product product) {
        // We need to add extra information
        String content = """
                Product Name: %s
                Category: %s
                Stock: %d
                
                Description:
                %s
                """.formatted(
                product.getName(),
                product.getCategory(),
                product.getStockQuantity(),
                product.getDescription());

        Map<String, Object> metadata = Map.of(
                "productId", product.getId(),
                "category", product.getCategory()
        );

        return new Document(content, metadata);
    }
}
