package com.saas.support.service;

import com.saas.support.model.SupportResponse;
import com.saas.support.model.TicketClassification;
import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.embedding.Embedding;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.input.Prompt;
import dev.langchain4j.model.input.PromptTemplate;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiEmbeddingModel;
import dev.langchain4j.service.AiServices;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class SupportAgentService {

    @Value("${app.openai.api-key}")
    private String apiKey;

    @Value("${app.support.confidence-threshold:0.70}")
    private double confidenceThreshold;

    private ChatLanguageModel chatModel;
    private EmbeddingModel embeddingModel;
    private EmbeddingStore<TextSegment> embeddingStore;
    private TicketClassifier classifier;

    @PostConstruct
    public void init() {
        this.chatModel = OpenAiChatModel.builder()
                .apiKey(apiKey)
                .modelName("gpt-4o-mini")
                .temperature(0.0)
                .build();

        this.embeddingModel = OpenAiEmbeddingModel.builder()
                .apiKey(apiKey)
                .modelName("text-embedding-3-small")
                .build();

        this.embeddingStore = new InMemoryEmbeddingStore<>();
        this.classifier = AiServices.create(TicketClassifier.class, this.chatModel);

        seedKnowledgeBase();
    }

    private void seedKnowledgeBase() {
        addDoc("Refund Policy: Full refund is eligible within 14 days of purchase. "
                + "After 14 days, plans are non-refundable but can be canceled anytime.",
                TicketClassification.Category.BILLING, "KB-BILLING-01");

        addDoc("Payment Methods: We support Visa, MasterCard, Amex, and PayPal. "
                + "Download PDF receipts under Settings > Billing.",
                TicketClassification.Category.BILLING, "KB-BILLING-02");

        addDoc("API Limits: Standard tier accounts have an API quota of 100 requests per minute. "
                + "Rate violations return HTTP 429.",
                TicketClassification.Category.TECHNICAL, "KB-TECH-01");

        addDoc("500 Errors: Verify request payloads against the OpenAPI v3 spec. "
                + "Review status.saas.io for service disruptions.",
                TicketClassification.Category.TECHNICAL, "KB-TECH-02");

        addDoc("Password Reset: Use the 'Forgot Password' link at login. The link expires in 30 minutes.",
                TicketClassification.Category.ACCOUNT_ACCESS, "KB-AUTH-01");

        addDoc("2FA Configuration: TOTP 2-Factor authentication can be activated in Security Settings.",
                TicketClassification.Category.ACCOUNT_ACCESS, "KB-AUTH-02");
    }

    private void addDoc(String text, TicketClassification.Category category, String source) {
        Metadata metadata = new Metadata();
        metadata.put("category", category.name());
        metadata.put("source", source);

        TextSegment segment = TextSegment.from(text, metadata);
        Embedding embedding = embeddingModel.embed(segment).content();
        embeddingStore.add(embedding, segment);
    }

    public SupportResponse process(String query) {
        // Step 1: Classify
        TicketClassification classification = classifier.classify(query);

        if (classification.category == TicketClassification.Category.OUT_OF_SCOPE) {
            return new SupportResponse(
                    "OUT_OF_SCOPE",
                    true,
                    "Query is out of scope or violates terms.",
                    classification.confidence,
                    "This inquiry falls outside our automated capabilities. A human agent has been notified.",
                    Collections.emptyList()
            );
        }

        // Step 2: Vector search with category metadata filtering
        Embedding queryEmb = embeddingModel.embed(query).content();
        List<EmbeddingMatch<TextSegment>> matches = embeddingStore.findRelevant(queryEmb, 2, 0.0);

        List<EmbeddingMatch<TextSegment>> categoryMatches = matches.stream()
                .filter(m -> classification.category.name().equals(m.embedded().metadata().getString("category")))
                .toList();

        if (categoryMatches.isEmpty()) {
            return new SupportResponse(
                    classification.category.name(),
                    true,
                    "No relevant knowledge base docs found for " + classification.category,
                    0.0,
                    "No relevant documentation found. Escalating to our support team.",
                    Collections.emptyList()
            );
        }

        double similarityScore = categoryMatches.get(0).score();
        double overallScore = Math.round(((classification.confidence + similarityScore) / 2.0) * 100.0) / 100.0;

        // Step 3: Confidence threshold check
        if (overallScore < this.confidenceThreshold) {
            return new SupportResponse(
                    classification.category.name(),
                    true,
                    String.format("Confidence (%.2f) below threshold (%.2f)", overallScore, confidenceThreshold),
                    overallScore,
                    "Your inquiry requires manual review. A support representative will take over.",
                    categoryMatches.stream().map(m -> m.embedded().metadata().getString("source")).distinct().toList()
            );
        }

        // Step 4: Grounded generation
        StringBuilder ctx = new StringBuilder();
        List<String> sources = new ArrayList<>();
        for (EmbeddingMatch<TextSegment> m : categoryMatches) {
            ctx.append(m.embedded().text()).append("\n");
            sources.add(m.embedded().metadata().getString("source"));
        }

        PromptTemplate template = PromptTemplate.from(
                "You are Tier-1 Support. Answer strictly using ONLY the context provided.\n"
                        + "If the context is insufficient to answer completely, respond with 'INSUFFICIENT_CONTEXT'.\n\n"
                        + "Context:\n{{context}}\n\n"
                        + "Question:\n{{question}}"
        );

        Prompt prompt = template.apply(Map.of("context", ctx.toString(), "question", query));
        String answer = chatModel.generate(prompt.text());

        if (answer.contains("INSUFFICIENT_CONTEXT")) {
            return new SupportResponse(
                    classification.category.name(),
                    true,
                    "Context did not provide enough details for a confident answer.",
                    overallScore,
                    "I don't have enough specifics to answer this accurately. Routing to a specialist.",
                    sources.stream().distinct().toList()
            );
        }

        return new SupportResponse(
                classification.category.name(),
                false,
                null,
                overallScore,
                answer,
                sources.stream().distinct().toList()
        );
    }
}
