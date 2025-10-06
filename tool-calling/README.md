### tool-calling

Demonstrates tool-augmented generation using Spring AI’s `@Tool` annotations. The app exposes endpoints to compare regular chat vs tool-enabled chat.

#### Features
- Inline Java tool class with `@Tool`
- Automatic tool discovery and invocation by the model
- Compare answers with and without tool usage

#### Requirements
- Java 25
- Ollama running locally with a small model (defaults to `qwen2.5:0.5b`)

From this folder, start Ollama (if not already running in another module):
```bash
docker compose -f ../chat-client/docker-compose.yml up -d
docker exec -it ollama ollama pull qwen2.5:0.5b
```

#### Configuration
`src/main/resources/application.yml`:

```yaml
spring:
  application:
    name: tool-calling
  ai:
    ollama:
      base-url: http://localhost:11434
      chat:
        options:
          model: qwen2.5:0.5b
server:
  port: 8083
logging:
  level:
    org.springframework.ai.chat.client.advisor: DEBUG
```

Key classes:
- `com.tr.toolcalling.ToolCallingApplication`
- `DateTimeTools#getCurrentDateTime()` marked with `@Tool`

#### Run
```bash
./gradlew :tool-calling:bootRun
```

#### Endpoints
- Without tools:
```bash
curl "http://localhost:8083/chat/notool"
```

- With tools (model can invoke `getCurrentDateTime`):
```bash
curl "http://localhost:8083/chat/withtool"
```

#### How it works
- The controller builds a `ChatClient` prompt and attaches `new DateTimeTools()` as a tool provider
- Spring AI inspects methods annotated with `@Tool` and makes them available to the model during inference
- The LLM decides to call the tool based on the user request

#### Dependencies
- `spring-ai-starter-model-ollama`
- `spring-boot-starter-web`

