package com.example.multi_agent_support_system.controller;

import com.example.multi_agent_support_system.entity.AgentLog;
import com.example.multi_agent_support_system.entity.Ticket;
import com.example.multi_agent_support_system.service.TicketService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tickets")
@CrossOrigin("*")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    // Create Ticket
    @PostMapping
    public ResponseEntity<Ticket> createTicket(@RequestBody Ticket ticket) {
        return ResponseEntity.ok(ticketService.createTicket(ticket));
    }

    // Get All Tickets
    @GetMapping
    public ResponseEntity<List<Ticket>> getAllTickets() {
        return ResponseEntity.ok(ticketService.getAllTickets());
    }

    // Get Ticket By Id
    @GetMapping("/{id}")
    public ResponseEntity<Ticket> getTicketById(@PathVariable Long id) {
        return ticketService.getTicketById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Get Logs By Ticket Id
    @GetMapping("/{id}/logs")
    public ResponseEntity<List<AgentLog>> getTicketLogs(@PathVariable("id") Long id) {
        return ResponseEntity.ok(ticketService.getLogsByTicketId(id));
    }
}