package com.example.multi_agent_support_system.service;

import com.example.multi_agent_support_system.dto.AiTicketResponse;
import com.example.multi_agent_support_system.entity.Ticket;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class AiWorkflowService {

    public AiTicketResponse process(Ticket ticket) {

        RestTemplate restTemplate = new RestTemplate();

        String url = "http://localhost:8000/process-ticket";

        AiTicketResponse response =
                restTemplate.postForObject(
                        url,
                        ticket,
                        AiTicketResponse.class
                );

        return response;
    }
}