package com.cth.sdm.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "sdm_document_sections")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DocumentSection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "header_id", nullable = false)
    @JsonIgnore
    private DocumentHeader documentHeader;

    @Column(nullable = false)
    private Integer sectionOrder;

    @Column(nullable = false, length = 255)
    private String sectionTitle;

    @Lob
    @Column(columnDefinition = "CLOB")
    private String sectionContent;
}
