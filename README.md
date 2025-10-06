## Spring AI Demo (Multi-Module)

This repository contains a set of focused Spring Boot examples showing how to use Spring AI with Ollama, tools, MCP (Model Context Protocol), and RAG with a pgvector-backed vector store.

Modules:
- `chat-client`: Minimal chat client with memory and structured output
- `tool-calling`: Inline Java tools via `@Tool` and tool-enabled chat
- `mcp`: Spring AI MCP server and client profiles demonstrating tool bridging
- `rag`: Retrieval-Augmented Generation with pgvector and `QuestionAnswerAdvisor`

### Prerequisites
- Java 25
- Docker and Docker Compose
- Ollama models: `llama3` and/or `qwen2.5:0.5b` (pull via Ollama)

### Start Ollama (and optional Open WebUI)
From `chat-client/`:

```bash
docker compose up -d
# Then pull at least one model (example):
docker exec -it ollama ollama pull llama3
```

### Start pgvector for RAG
From `rag/`:

```bash
docker compose up -d
```

### Build

```bash
./gradlew build
```

### Run modules
- `chat-client` (port 8082):
```bash
./gradlew :chat-client:bootRun
```

- `tool-calling` (port 8083):
```bash
./gradlew :tool-calling:bootRun
```

- `mcp` server (port 8084):
```bash
./gradlew :mcp:bootRun --args='--spring.profiles.active=server'
```

- `mcp` client (port 8085):
```bash
./gradlew :mcp:bootRun --args='--spring.profiles.active=client'
```

- `rag` (port 8086):
```bash
./gradlew :rag:bootRun
```

### Quick test requests

Chat Client:
```bash
curl "http://localhost:8082/chat?userInput=Hello&temperature=0.7&conversationId=demo"
curl "http://localhost:8082/chat/structured"
```

Tool Calling:
```bash
curl "http://localhost:8083/chat/notool"
curl "http://localhost:8083/chat/withtool"
```

MCP (start server first on 8084):
```bash
curl "http://localhost:8085/client/mcp/tools"
curl "http://localhost:8085/client/mcp/time?tz=Europe/London"
curl "http://localhost:8085/client/withllm"
```

RAG:
```bash
curl "http://localhost:8086/rag?userInput=What is Spring?"
```

### Technologies
- Spring Boot 3.5.x
- Spring AI 1.0.x (Ollama, tools, advisors, vector store)
- Ollama (local LLMs)
- pgvector (PostgreSQL extension) for embeddings

See each module README for details and configuration.


