package com.tr.rag;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@SpringBootApplication
public class RagApplication {

    static void main(String[] args) {
        SpringApplication.run(RagApplication.class, args);
    }

    @RestController
    @RequestMapping("/rag")
    public static class RagController {
        private final ChatClient chatClient;

        public RagController(ChatClient chatClient) {
            this.chatClient = chatClient;
        }

        @GetMapping
        String generation(String userInput) {
            return this.chatClient.prompt()
                    .advisors(new SimpleLoggerAdvisor())
                    .system("""
                              You are a helpful Spring assistant. 
                              Answer ONLY from the provided context. 
                              If not found, say 'Not Found'.
                            """)
                    .user(userInput)
                    .call()
                    .content();
        }
    }

    @Configuration
    public static class CustomConfiguration {

        @Value("classpath:spring.txt")
        private Resource resource;

        @Bean
        ChatClient chatClient(ChatClient.Builder builder, VectorStore vectorStore) {
            vectorStore.add(documents());
            return builder
                    .defaultAdvisors(new QuestionAnswerAdvisor(vectorStore),
                            new SimpleLoggerAdvisor())
                    .build();
        }

        @Bean
        List<Document> documents() {
            var documentReader = new TextReader(resource);
            return documentReader.read();
        }
    }

}
