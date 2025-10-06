### rag

Retrieval-Augmented Generation using Spring AI with pgvector. Documents are loaded from `classpath:spring.txt`, embedded, stored in PostgreSQL with pgvector, and used to answer questions via `QuestionAnswerAdvisor`.

#### Features
- Vector store backed by PostgreSQL + pgvector
- Document ingestion on startup via `TextReader`
- RAG-style QA constrained to provided context

#### Requirements
- Java 25
- Docker (for pgvector)
- Ollama running locally (default model: `llama3`)

Start database:
```bash
docker compose up -d
```

If Ollama not already running, you can reuse the compose in `../chat-client`:
```bash
docker compose -f ../chat-client/docker-compose.yml up -d
docker exec -it ollama ollama pull llama3
```

#### Configuration
`src/main/resources/application.yml`:

```yaml
spring:
  ai:
    ollama:
      base-url: http://localhost:11434
      chat:
        options:
          model: llama3
    vectorstore:
      pgvector:
        initialize-schema: true
  application:
    name: rag
  datasource:
    url: jdbc:postgresql://localhost:5432/appdb
    username: app
    password: app
server:
  port: 8086
logging:
  level:
    org.springframework.ai.chat.client.advisor: DEBUG
```

Key classes:
- `com.tr.rag.RagApplication`
  - `CustomConfiguration` loads `spring.txt` documents into the vector store
  - `QuestionAnswerAdvisor` enables context-aware answers

#### Run
```bash
./gradlew :rag:bootRun
```

#### Endpoint
Ask a question (answers only from indexed context):
```bash
curl "http://localhost:8086/rag?userInput=What is Spring?"
```

#### How it works
- On app startup, `documents()` reads `spring.txt` and adds embeddings to the pgvector store
- The `QuestionAnswerAdvisor` retrieves relevant chunks and the model answers using only that context
- If no context match is found, the system prompt instructs to reply “Not Found”

#### Dependencies
- `spring-ai-advisors-vector-store`
- `spring-ai-starter-vector-store-pgvector`
- `spring-ai-starter-model-ollama`
- `spring-boot-starter-web`

