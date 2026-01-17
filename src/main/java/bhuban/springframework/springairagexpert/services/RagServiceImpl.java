package bhuban.springframework.springairagexpert.services;

import bhuban.springframework.springairagexpert.model.Answer;
import bhuban.springframework.springairagexpert.model.Question;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@Service
public class RagServiceImpl implements OpenAIService {

    private static final Logger log = LoggerFactory.getLogger(RagServiceImpl.class);

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    @Value("classpath:/templates/rag-prompt-template-meta.st")
    private Resource ragPromptTemplate;

    @Override
    public Answer getAnswer(Question question) {

        // 1️⃣ Retrieve relevant documents
        List<Document> documents = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(question.question())
                        .topK(5)
                        .build()
        );

        if (documents.isEmpty()) {
            log.warn("No documents found for query: {}", question.question());
        }

        String context = documents.stream()
                .map(Document::getContent)
                .collect(java.util.stream.Collectors.joining("\n\n"));

        // 2️⃣ Create prompt
        PromptTemplate template = new PromptTemplate(ragPromptTemplate);
        Prompt prompt = template.create(Map.of(
                "input", question.question(),
                "documents", context
        ));

        // 3️⃣ Call LLM
        String answer = chatClient
                .prompt(prompt)
                .call()
                .content();

        return new Answer(answer);
    }
}
