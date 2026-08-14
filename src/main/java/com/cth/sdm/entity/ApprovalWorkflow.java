package com.cth.sdm.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "sdm_approval_workflows")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApprovalWorkflow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long headerId;

    @Column(nullable = false, length = 50)
    private String action; // SUBMITTED, APPROVED, REJECTED

    @Column(nullable = false, length = 100)
    private String actorUsername;

    @Column(length = 1000)
    private String comments;

    @Builder.Default
    private LocalDateTime actionTimestamp = LocalDateTime.now();
}
