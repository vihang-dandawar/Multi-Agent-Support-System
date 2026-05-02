package com.example.multi_agent_support_system.repository;

import com.example.multi_agent_support_system.entity.AgentLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AgentLogRepository extends JpaRepository<AgentLog, Long> {

    List<AgentLog> findByTicketIdOrderByCreatedAtAsc(Long ticketId);
}
