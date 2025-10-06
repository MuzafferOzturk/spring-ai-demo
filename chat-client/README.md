### chat-client

Minimal Spring AI chat client using Ollama with memory, temperature control, and a structured output example.

#### Features
- Uses `ChatClient` with a default system prompt
- Message window memory via `MessageChatMemoryAdvisor`
- Temperature configurable per request
- Structured output mapped to a Java record

#### Requirements
- Java 25
- Ollama running locally and a pulled model (default: `llama3`)

Start Ollama once (from this folder):
```bash
docker compose up -d
docker exec -it ollama ollama pull llama3
```

#### Configuration
`src/main/resources/application.yml`:

```yaml
spring:
  application:
    name: chat-client
  ai:
    ollama:
      base-url: http://localhost:11434
      chat:
        options:
          model: llama3
server:
  port: 8082
logging:
  level:
    org.springframework.ai.chat.client.advisor: DEBUG
```

Key classes:
- `com.tr.chatclient.ChatClientApplication` defines endpoints and config
- Default system prompt: “friendly rap-style bot”

#### Run
```bash
./gradlew :chat-client:bootRun
```

#### Endpoints
- Chat with memory and temperature:
```bash
curl "http://localhost:8082/chat?userInput=Hello&temperature=0.7&conversationId=demo"
```

- Structured output example (filmography):
```bash
curl "http://localhost:8082/chat/structured"
```

#### How it works
- A `ChatClient` bean is built with a default system prompt and a `MessageChatMemoryAdvisor` bound to an in-memory repository
- Each request can pass `conversationId` to maintain context windows across turns
- For structured output, `entity(ActorsFilms.class)` maps model output to a Java record

#### Dependencies
- `spring-ai-starter-model-ollama`
- `spring-boot-starter-web`

