package com.example.week14FunctionCalling.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST Controller for chat interface with function calling
 * Tools are registered as beans in FunctionConfiguration
 */
@RestController
@RequestMapping("/chat")
public class ChatController {

        private final ChatClient chatClient;

        public ChatController(ChatClient.Builder chatClientBuilder) {
                // Build ChatClient with SimpleLoggerAdvisor to see what's happening
                this.chatClient = chatClientBuilder
                                .defaultAdvisors(new SimpleLoggerAdvisor())
                                .build();
        }

        /**
         * Chat endpoint with function calling support
         * 
         * @param request Map containing "message" key
         * @return Map containing "reply" key
         */
        @PostMapping
        public Map<String, String> chat(@RequestBody Map<String, String> request) {
                String message = request.get("message");

                String response = chatClient.prompt()
                                .user(message)
                                .toolNames("weatherFunction", "flightFunction")
                                .call()
                                .content();

                return Map.of("reply", response);
        }
}
