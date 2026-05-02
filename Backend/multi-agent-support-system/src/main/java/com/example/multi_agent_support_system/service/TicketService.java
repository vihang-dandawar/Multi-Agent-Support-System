package com.example.multi_agent_support_system.service;

import com.example.multi_agent_support_system.dto.AiTicketResponse;
import com.example.multi_agent_support_system.entity.AgentLog;
import com.example.multi_agent_support_system.entity.Ticket;
import com.example.multi_agent_support_system.repository.AgentLogRepository;
import com.example.multi_agent_support_system.repository.TicketRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class TicketService {

    private static final Logger log = LoggerFactory.getLogger(TicketService.class);

    private final TicketRepository ticketRepository;
    private final AgentLogRepository agentLogRepository;
    private final AiWorkflowService aiWorkflowService;

    private static final double CONFIDENCE_THRESHOLD = 0.7;

    public TicketService(TicketRepository ticketRepository,
                         AgentLogRepository agentLogRepository,
                         AiWorkflowService aiWorkflowService) {
        this.ticketRepository = ticketRepository;
        this.agentLogRepository = agentLogRepository;
        this.aiWorkflowService = aiWorkflowService;
    }

    public Ticket createTicket(Ticket ticket) {

        ticket.setStatus("OPEN");

        // 🧠 Measure AI latency
        long start = System.currentTimeMillis();

        AiTicketResponse ai = null;

        try {
            ai = aiWorkflowService.process(ticket);
        } catch (Exception e) {
            log.error("AI SERVICE ERROR", e);
        }

        long latency = System.currentTimeMillis() - start;
        log.info("AI_LATENCY: {} ms", latency);

        // ❗ Fallback handling
        if (ai == null) {
            ticket.setStatus("ESCALATED");
            ticket.setAiResponse("AI service unavailable. Escalated to human support.");
            ticket.setAiConfidence(0.0);
            ticket.setAssignedDepartment("HUMAN_SUPPORT");

            Ticket saved = ticketRepository.save(ticket);

            saveLog(saved.getId(),
                    "SYSTEM_FALLBACK",
                    "AI service failed → escalated");

            log.warn("FALLBACK_TRIGGERED for ticketId={}", saved.getId());

            return saved;
        }

        // 🔹 Apply AI output
        ticket.setCategory(ai.getCategory());
        ticket.setPriority(ai.getPriority());
        ticket.setAiResponse(ai.getResponse());
        ticket.setAiConfidence(ai.getConfidence());

        // 🔹 Department mapping
        Map<String, String> deptMap = Map.of(
                "BILLING", "FINANCE",
                "ACCOUNT", "ACCOUNT_SUPPORT",
                "TECHNICAL", "TECH_TEAM"
        );

        ticket.setAssignedDepartment(
                deptMap.getOrDefault(ai.getCategory(), "CUSTOMER_SUPPORT")
        );

        // 🔹 Smart escalation
        boolean shouldEscalate =
                ai.isEscalate() || ai.getConfidence() < CONFIDENCE_THRESHOLD;

        ticket.setStatus(shouldEscalate ? "ESCALATED" : "RESOLVED");

        Ticket saved = ticketRepository.save(ticket);

        // 📊 Metrics logging (VERY IMPORTANT)
        log.info("METRICS → ticketId={}, confidence={}, escalated={}, latency={}ms",
                saved.getId(),
                ai.getConfidence(),
                shouldEscalate,
                latency
        );

        // 🔹 Agent logs
        saveLog(saved.getId(),
                "LANGGRAPH_TRIAGE",
                "Category: " + ai.getCategory()
                        + ", Priority: " + ai.getPriority());

        saveLog(saved.getId(),
                "LANGGRAPH_RESOLVER",
                "Response: " + ai.getResponse()
                        + " | Confidence: " + ai.getConfidence());

        saveLog(saved.getId(),
                "LANGGRAPH_ESCALATION",
                shouldEscalate
                        ? "Escalated (confidence: " + ai.getConfidence() + ")"
                        : "Resolved (confidence: " + ai.getConfidence() + ")");

        return saved;
    }

    public List<Ticket> getAllTickets() {
        return ticketRepository.findAll();
    }

    public Optional<Ticket> getTicketById(Long id) {
        return ticketRepository.findById(id);
    }

    public List<AgentLog> getLogsByTicketId(Long id) {
        return agentLogRepository
                .findByTicketIdOrderByCreatedAtAsc(id);
    }

    private void saveLog(Long ticketId,
                         String agent,
                         String decision) {

        AgentLog logEntry = AgentLog.builder()
                .ticketId(ticketId)
                .agentName(agent)
                .decision(decision)
                .build();

        agentLogRepository.save(logEntry);
    }
}