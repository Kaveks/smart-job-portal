
package com.kaveks.resumeservice.model;

import com.kaveks.commonlib.domain.resume.ResumeTemplate;
import com.kaveks.commonlib.domain.resume.ResumeVisibility;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(
        name = "resumes",
        indexes = {
                @Index(name = "idx_resumes_candidate_id", columnList = "candidate_id"),
                @Index(name = "idx_resumes_candidate_default", columnList = "candidate_id, is_default")
        }
)
public class Resume {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(name = "candidate_id", nullable = false)
    private Long candidateId;

    @Builder.Default
    @Column(nullable = false)
    private Integer completionScore = 0;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ResumeTemplate template = ResumeTemplate.PROFESSIONAL;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ResumeVisibility visibility = ResumeVisibility.PUBLIC;

    @Builder.Default
    @Column(name = "is_default", nullable = false)
    private boolean isDefault = false;

    @Builder.Default
    @Column(nullable = false)
    private boolean active=true;

    @Embedded
    private PersonalInfo personalInfo;

    @Column(columnDefinition = "TEXT")
    private String summary;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
