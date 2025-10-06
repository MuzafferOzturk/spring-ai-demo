package com.tr.mcp;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.modelcontextprotocol.client.McpSyncClient;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@SpringBootApplication
@Profile("client")
public class McpClientApplication {

    static void main(String[] args) {
        SpringApplication.run(McpClientApplication.class, args);
    }

    @RestController
    @RequestMapping("/client")
    static class McpTestController {

        private final SyncMcpToolCallbackProvider toolCallbackProvider;
        private final ObjectMapper objectMapper;
        private final ChatClient chatClient;

        McpTestController(SyncMcpToolCallbackProvider toolCallbackProvider, ObjectMapper objectMapper, ChatClient chatClient) {
            this.objectMapper = objectMapper;
            this.toolCallbackProvider = toolCallbackProvider;
            this.chatClient = chatClient;
        }

        @GetMapping("/mcp/tools")
        public Object listTools() {
            return toolCallbackProvider.getToolCallbacks();
        }

        @GetMapping("/mcp/time")
        public Object callGetTime(@RequestParam(defaultValue = "Europe/Istanbul") String tz) {
            return Arrays.stream(toolCallbackProvider.getToolCallbacks())
                    .filter(toolCallback -> toolCallback.getToolDefinition().name().equals("spring_ai_mcp_client_local_mcp_server_getTime"))
                    .map(toolCallback -> {
                        try {
                            return toolCallback.call(objectMapper.writeValueAsString(Map.of("tz", tz)));
                        } catch (JsonProcessingException e) {
                            throw new RuntimeException(e);
                        }
                    })
                    .findFirst()
                    .toString();
        }

        @GetMapping("/withllm")
        String withTool() {
            return this.chatClient.prompt()
                    .advisors(new SimpleLoggerAdvisor())
                    .user("What is the current date and time in Europe/London?")
                    .toolCallbacks(toolCallbackProvider.getToolCallbacks())
                    .call()
                    .content();
        }
    }

    @Configuration
    public static class ChatClientConfiguration {

        @Bean
        ChatClient chatClient(ChatClient.Builder builder) {
            return builder.build();
        }
    }
}
