package com.cth.sdm.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sdm_document_headers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentHeader {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 3)
    private String appCode; // e.g. "SDM"

    @Column(nullable = false, length = 20)
    private String docIdCode; // e.g. "P101", "P201"

    @Column(nullable = false)
    private Integer phaseNum; // 1..7

    @Column(nullable = false, length = 100)
    private String phaseName;

    @Column(nullable = false, length = 255)
    private String deliverableTitle;

    @Lob
    @Column(columnDefinition = "CLOB")
    private String description;

    @Builder.Default
    @Column(length = 20)
    private String versionNum = "1.0";

    @Column(length = 50)
    private String docCode;

    @Builder.Default
    @Column(length = 50)
    private String status = "DRAFT"; // DRAFT, SUBMITTED_PENDING_APPROVAL, APPROVED, REJECTED

    @Column(length = 100)
    private String makerUsername;

    @Column(length = 100)
    private String checkerUsername;

    @Column(length = 500)
    private String filePath;

    @Column(length = 50)
    private String fileType;

    @Builder.Default
    private LocalDateTime uploadedAt = LocalDateTime.now();

    private LocalDateTime approvedAt;

    @OneToMany(mappedBy = "documentHeader", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("sectionOrder ASC")
    @Builder.Default
    private List<DocumentSection> sections = new ArrayList<>();

    public void addSection(DocumentSection section) {
        sections.add(section);
        section.setDocumentHeader(this);
    }
}
