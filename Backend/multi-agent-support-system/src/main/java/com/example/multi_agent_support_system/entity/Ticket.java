package com.example.multi_agent_support_system.entity;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "tickets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(length = 2000)
    private String description;

    private String category;     // billing, technical, account

    private String priority;     // HIGH, MEDIUM, LOW

    private String status;       // OPEN, IN_PROGRESS, RESOLVED, ESCALATED

    private Double aiConfidence;

    private String assignedDepartment;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @Column(length = 3000)
    private String aiResponse;


    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }


}