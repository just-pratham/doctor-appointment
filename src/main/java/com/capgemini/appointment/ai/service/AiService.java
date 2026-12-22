package com.capgemini.appointment.ai.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.ai.document.Document;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;

@Service
public class AiService {

    private final ChatClient chatClient;
    private final VectorStore vectorStore;

    public AiService(ChatClient.Builder chatClientBuilder, VectorStore vectorStore) {
        this.chatClient = chatClientBuilder.build();
        this.vectorStore = vectorStore;
    }

    public String ask(String question) {
        return chatClient.prompt()
                .user(question)
                .call()
                .content();
    }

    public String answerFaq(String question) {
        List<Document> matchingDocuments = vectorStore.similaritySearch(
                SearchRequest.builder().query(question).topK(5).build());
        String context = matchingDocuments.stream()
                .map(Document::getText)
                .collect(Collectors.joining("\n\n"));

        return chatClient.prompt()
                .system("Answer the question using only the supplied document context. "
                        + "If the context does not contain the answer, say that the uploaded documents do not provide that information.")
                .user("Document context:\n" + context + "\n\nQuestion:\n" + question)
                .call()
                .content();
    }
}
