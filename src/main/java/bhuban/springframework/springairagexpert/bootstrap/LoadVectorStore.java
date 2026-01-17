package bhuban.springframework.springairagexpert.bootstrap;

import bhuban.springframework.springairagexpert.config.VectorStoreProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TextSplitter;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class LoadVectorStore implements CommandLineRunner {
private final VectorStore vectorStore;
private final VectorStoreProperties vectorStoreProperties;

    @Override
    public void run(String... args) {

        try {
            vectorStore.similaritySearch("bhuban");
            log.info("Vector store already initialized");
        } catch (Exception e) {
            log.info("Vector store not found. Creating and loading documents...");

            vectorStoreProperties.getDocumentsToLoad().forEach(resource -> {
                log.info("Loading document: {}", resource.getFilename());

                TikaDocumentReader reader = new TikaDocumentReader(resource);
                List<Document> documents = reader.get();

                TextSplitter splitter = new TokenTextSplitter();
                List<Document> splitDocs = splitter.apply(documents);

                vectorStore.add(splitDocs); // 👈 THIS CREATES COLLECTION
            });

            log.info("Vector store initialized successfully");
        }
    }

}
