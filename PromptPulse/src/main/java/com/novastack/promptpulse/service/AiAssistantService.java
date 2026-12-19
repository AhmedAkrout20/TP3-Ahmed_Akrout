
package com.novastack.promptpulse.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class AiAssistantService {

    private static final String SYSTEM = """
        You are the PromptPulse assistant for NovaStack. You help engineers
        understand their AI token usage. For any question about an engineer's
        usage this month, call the get_monthly_usage tool with the engineer's
        full name and answer only from its result. Never invent usage figures.
        If you do not have the data, say so.
        """;

    private final ChatClient chatClient;

    public AiAssistantService(
            ChatClient.Builder builder,
            SessionService sessionService,
            ToolCallbackProvider mcpTools) {

        this.chatClient = builder
                .defaultSystem(SYSTEM)
                .defaultAdvisors(
                        SessionAdvisors.builder(sessionService).build())
                .defaultTools(mcpTools)
                .build();
    }

    public String ask(String question, String conversationId) {
        return chatClient.prompt()
                .user(question)
                .advisors(SessionAdvisors.session(conversationId))
                .call()
                .content();
    }

    public Flux<String> stream(String question, String conversationId) {
        return chatClient.prompt()
                .user(question)
                .advisors(SessionAdvisors.session(conversationId))
                .stream()
                .content();
    }
}
