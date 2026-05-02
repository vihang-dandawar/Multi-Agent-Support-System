package com.example.multi_agent_support_system.ai;

import com.example.multi_agent_support_system.entity.Ticket;
import com.example.multi_agent_support_system.service.OpenRouterService;
import org.springframework.stereotype.Component;

@Component
public class EscalationAgent {

    private final OpenRouterService openRouterService;

    public EscalationAgent(OpenRouterService openRouterService) {
        this.openRouterService = openRouterService;
    }

    public boolean shouldEscalate(Ticket ticket) {

        String prompt = """
        You are an enterprise support escalation system.

        Decide whether this support ticket should be sent to a HUMAN agent.

        Escalate if:
        - fraud
        - hacked account
        - duplicate payment
        - refund dispute
        - legal complaint
        - angry customer threat
        - repeated unresolved issue
        - highly sensitive request

        Return ONLY:

        DECISION: YES or NO
        REASON: short reason

        Ticket Title: %s
        Description: %s
        Category: %s
        Priority: %s
        """.formatted(
                ticket.getTitle(),
                ticket.getDescription(),
                ticket.getCategory(),
                ticket.getPriority()
        );

        try {
            String result = openRouterService.askLLM(prompt)
                    .toUpperCase();

            return result.contains("DECISION: YES");

        } catch (Exception e) {

            // fallback safe rules
            return "HIGH".equals(ticket.getPriority());
        }
    }
}