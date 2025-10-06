package com.tr.toolcalling;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;

@SpringBootApplication
public class ToolCallingApplication {

    static void main(String[] args) {
        SpringApplication.run(ToolCallingApplication.class, args);
    }

    @RestController
    @RequestMapping("/chat")
    public static class ChatController {
        private final ChatClient chatClient;

        public ChatController(ChatClient chatClient) {
            this.chatClient = chatClient;
        }

        @GetMapping("/notool")
        String withoutTool() {
            return this.chatClient.prompt()
                    .advisors(new SimpleLoggerAdvisor())
                    .user("What is the current date and time?")
                    .call()
                    .content();
        }

        @GetMapping("/withtool")
        String withTool() {
            return this.chatClient.prompt()
                    .advisors(new SimpleLoggerAdvisor())
                    .user("What is the current date and time?")
                    .tools(new DateTimeTools())
                    .call()
                    .content();
        }
    }

    static class DateTimeTools {

        @Tool(description = "Get the current date and time in the user's timezone")
        String getCurrentDateTime() {
            return LocalDateTime.now().atZone(LocaleContextHolder.getTimeZone().toZoneId()).toString();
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
