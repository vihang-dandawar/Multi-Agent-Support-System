package com.example.multi_agent_support_system.ai;

import com.example.multi_agent_support_system.entity.Ticket;
import com.example.multi_agent_support_system.service.OpenRouterService;
import org.springframework.stereotype.Component;

@Component
public class ResolverAgent {

    private final OpenRouterService openRouterService;

    public ResolverAgent(OpenRouterService openRouterService) {
        this.openRouterService = openRouterService;
    }

    public String generateResponse(Ticket ticket) {

        String prompt = """
        You are a professional customer support agent.

        Draft a short helpful response for this ticket.

        Ticket Title: %s
        Description: %s
        Category: %s

        Keep response polite, clear, and under 80 words.
        """.formatted(
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getCategory()
        );

        try {
            return openRouterService.askLLM(prompt);
        } catch (Exception e) {
            return "Thank you for contacting support. Our team is reviewing your issue.";
        }
    }
}