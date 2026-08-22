# Tier-1 Customer Support AI Employee (Spring Boot + LangChain4j)

A production-ready Spring Boot microservice implementing automated Tier-1 customer support triage, vector-based retrieval augmented generation (RAG), and confidence-gated human escalation.

## Features
- **Structured Classification**: Evaluates intent domain (Billing, Technical, Account Access, Out of Scope) with confidence scoring.
- **In-Memory Vector Store**: RAG using `InMemoryEmbeddingStore` and `OpenAIEmbeddings` with category metadata filtering.
- **Confidence-Gated Escalation**: Escalates queries scoring below the defined threshold (default: 0.70) or flagged as out-of-scope/insufficient context with clear visible rationale.
- **Embedded Web Chat UI**: Built-in dark-themed chat interface showing live classification metadata and escalation states.

## Getting Started

1. **Set Environment Variable:**
   ```bash
   export OPENAI_API_KEY="your-openai-api-key"
   ```

2. **Build and Run:**
   ```bash
   mvn clean spring-boot:run
   ```

3. **Access the Chat Interface:**
   Open [http://localhost:8080](http://localhost:8080) in your browser.
