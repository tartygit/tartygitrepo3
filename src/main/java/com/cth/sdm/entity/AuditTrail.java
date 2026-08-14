package com.cth.sdm.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "sdm_audit_trails")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditTrail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String actionType; // UPLOAD, APPROVE, REJECT, LOGIN, LOCK, WATCHER_INGEST

    @Column(nullable = false, length = 50)
    private String entityName;

    @Column(length = 100)
    private String entityId;

    @Column(nullable = false, length = 100)
    private String performedBy;

    @Lob
    @Column(columnDefinition = "CLOB")
    private String details;

    @Builder.Default
    private LocalDateTime eventTimestamp = LocalDateTime.now();
}
