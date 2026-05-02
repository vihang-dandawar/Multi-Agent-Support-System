package com.example.multi_agent_support_system.ai;

import com.example.multi_agent_support_system.entity.Ticket;
import com.example.multi_agent_support_system.service.OpenRouterService;
import org.springframework.stereotype.Component;

@Component
public class TriageAgent {

    private final OpenRouterService openRouterService;

    public TriageAgent(OpenRouterService openRouterService) {
        this.openRouterService = openRouterService;
    }

    public Ticket analyze(Ticket ticket) {

        String prompt = """
Classify this support ticket carefully.

Use these rules:

HIGH:
- payment deducted
- fraud
- hacked account
- legal complaint
- duplicate charge

MEDIUM:
- login issue
- password reset
- technical errors

LOW:
- general questions
- information request

Return ONLY:

CATEGORY: <BILLING/ACCOUNT/TECHNICAL/GENERAL>
PRIORITY: <HIGH/MEDIUM/LOW>
DEPARTMENT: <value>

Ticket:
Title: %s
Description: %s
"""            .formatted(
                ticket.getTitle(),
                ticket.getDescription()
        );

        try {
            String result = openRouterService.askLLM(prompt);

            String upper = result.toUpperCase();

            if (upper.contains("BILLING"))
                ticket.setCategory("BILLING");
            else if (upper.contains("ACCOUNT"))
                ticket.setCategory("ACCOUNT");
            else if (upper.contains("TECHNICAL"))
                ticket.setCategory("TECHNICAL");
            else
                ticket.setCategory("GENERAL");

            if (upper.contains("HIGH"))
                ticket.setPriority("HIGH");
            else if (upper.contains("MEDIUM"))
                ticket.setPriority("MEDIUM");
            else
                ticket.setPriority("LOW");

            if (ticket.getCategory().equals("BILLING"))
                ticket.setAssignedDepartment("FINANCE");
            else if (ticket.getCategory().equals("ACCOUNT"))
                ticket.setAssignedDepartment("ACCOUNT_SUPPORT");
            else if (ticket.getCategory().equals("TECHNICAL"))
                ticket.setAssignedDepartment("TECH_TEAM");
            else
                ticket.setAssignedDepartment("CUSTOMER_SUPPORT");

        } catch (Exception e) {

            ticket.setCategory("GENERAL");
            ticket.setPriority("LOW");
            ticket.setAssignedDepartment("CUSTOMER_SUPPORT");
        }

        return ticket;
    }
}