package com.africinvest.erp.domain.ai.reporting;

import com.africinvest.erp.domain.userManagement.AIUser;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "ai_saved_report")
public class SavedReport {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String title;

  private String subject;

  private String templateId;

  @Lob
  @Column(columnDefinition = "LONGTEXT")
  private String html;

  private LocalDateTime createdAt;

  private LocalDateTime updatedAt;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "user_id")
  private AIUser user;

  public SavedReport(String title, String subject, String templateId, String html, AIUser user) {
    this.title = title;
    this.subject = subject;
    this.templateId = templateId;
    this.html = html;
    this.user = user;
    this.createdAt = LocalDateTime.now();
    this.updatedAt = this.createdAt;
  }
}
