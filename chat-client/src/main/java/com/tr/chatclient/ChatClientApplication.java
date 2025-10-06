package com.tr.chatclient;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.ollama.api.OllamaOptions;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@SpringBootApplication
public class ChatClientApplication {

    static void main(String[] args) {
        SpringApplication.run(ChatClientApplication.class, args);
    }

    @RestController
    @RequestMapping("/chat")
    public static class ChatController {
        private final ChatClient chatClient;

        public ChatController(ChatClient chatClient) {
            this.chatClient = chatClient;
        }

        @GetMapping
        String generation(String userInput, @RequestParam(required = false, defaultValue = "0.8") double temperature, @RequestParam(required = false, defaultValue = "default") String conversationId) {
            return this.chatClient.prompt()
                    .advisors(new SimpleLoggerAdvisor())
                    .advisors(advisorSpec -> advisorSpec.param(ChatMemory.CONVERSATION_ID, conversationId))
                    .user(userInput)
                    .options(OllamaOptions.builder().temperature(temperature).build())
                    .call()
                    .content();
        }

        record ActorsFilms(String actor, List<String> movies) {
        }

        @GetMapping("/structured")
        ActorsFilms structuredGeneration() {
            return this.chatClient.prompt()
                    .advisors(new SimpleLoggerAdvisor())
                    .user(u -> u.text("Generate the filmography of 5 movies for {actor}.")
                            .param("actor", "Tom Hanks"))
                    .call()
                    .entity(ActorsFilms.class);
        }
    }

    @Configuration
    public static class ChatClientConfiguration {

        @Bean
        ChatClient chatClient(ChatClient.Builder builder, ChatMemory chatMemory) {
            return builder.defaultSystem("You are a friendly chat bot that answers question in the voice of a Rapper")
                    .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                    .build();
        }
    }

}
