package com.tr.mcp;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

@Profile("server")
@SpringBootApplication
public class McpServerApplication {

    static void main(String[] args) {
        SpringApplication.run(McpServerApplication.class, args);
        var timeService = new TimeService();
        var time = timeService.getTime("Europe/Istanbul");
        System.out.println(time);
    }


    @Configuration
    static class ToolConfig {
        @Bean
        ToolCallbackProvider toolCallbackProvider(TimeService timeService) {
            return MethodToolCallbackProvider.builder().toolObjects(timeService).build();
        }
    }

    @Service
    static class TimeService {
        record Time(String time) {}
        @Tool(description = "Get time information by time zone")
        public Time getTime(@ToolParam(description = "e.g. Europe/Istanbul") String tz) {
            return new Time(ZonedDateTime.ofInstant(Instant.now(), ZoneId.of(tz)).toString());
        }
    }

}
