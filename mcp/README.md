### mcp

Demonstrates Spring AI with the Model Context Protocol (MCP). This module can run as:
- an MCP Server that exposes a `getTime` tool
- an MCP Client that connects to the server via SSE and uses LLM tool-calling

#### Features
- MCP Server using Spring AI tool annotations and `MethodToolCallbackProvider`
- MCP Client using `SyncMcpToolCallbackProvider` to discover and call tools
- LLM-integrated tool invocation via `ChatClient`

#### Requirements
- Java 25
- Ollama running locally (defaults to `qwen2.5:0.5b` for the client)

Start (if needed) Ollama from the shared compose:
```bash
docker compose -f ../chat-client/docker-compose.yml up -d
docker exec -it ollama ollama pull qwen2.5:0.5b
```

#### Configuration
- Server config `src/main/resources/application-server.yml`:

```yaml
server:
  port: 8084
```

- Client config `src/main/resources/application-client.yml`:

```yaml
server:
  port: 8085
spring:
  ai:
    ollama:
      base-url: http://localhost:11434
      chat:
        options:
          model: qwen2.5:0.5b
    mcp:
      client:
        sse:
          connections:
            local-mcp-server:
              url: http://localhost:8084
```

Key classes:
- Server: `com.tr.mcp.McpServerApplication`
  - `TimeService#getTime(String tz)` exposed via `@Tool`
  - `ToolCallbackProvider` from `MethodToolCallbackProvider`
- Client: `com.tr.mcp.McpClientApplication`
  - Endpoints to list tools, call time tool, and ask LLM with tools

#### Run
- Start MCP Server:
```bash
./gradlew :mcp:bootRun --args='--spring.profiles.active=server'
```

- Start MCP Client:
```bash
./gradlew :mcp:bootRun --args='--spring.profiles.active=client'
```

#### Endpoints (Client)
```bash
curl "http://localhost:8085/client/mcp/tools"
curl "http://localhost:8085/client/mcp/time?tz=Europe/London"
curl "http://localhost:8085/client/withllm"
```

#### How it works
- Server registers `TimeService` as a tool source; methods annotated with `@Tool` become MCP tools
- Client uses `SyncMcpToolCallbackProvider` to fetch available tools from the server and register them for the `ChatClient`
- When the prompt requires tool data, the LLM can invoke the MCP tool to retrieve the answer

#### Dependencies
- `spring-ai-starter-mcp-server`
- `spring-ai-starter-mcp-server-webmvc`
- `spring-ai-starter-mcp-client`
- `spring-ai-starter-model-ollama`

