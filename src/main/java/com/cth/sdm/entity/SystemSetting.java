package com.cth.sdm.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "sdm_system_settings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SystemSetting {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String settingKey;

    @Column(length = 1000)
    private String settingValue;

    @Column(length = 255)
    private String description;

    @Builder.Default
    private LocalDateTime updatedAt = LocalDateTime.now();
}
