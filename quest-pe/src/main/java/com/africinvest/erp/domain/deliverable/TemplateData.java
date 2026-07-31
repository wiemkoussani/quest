package com.africinvest.erp.domain.deliverable;

import jakarta.persistence.*;
import java.util.Date;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import org.hibernate.envers.Audited;

@Entity
@BatchSize(size = 20)
@Audited
@Getter
@Setter
public class TemplateData {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Date submissionTime;

  @Column(columnDefinition = "TEXT")
  private String submission;

  @ManyToOne
  private TemplateInstance templateInstance;

  public TemplateData() {
    this.setSubmissionTime(new Date());
    this.submission = "{}";
  }

  public TemplateData(String submission, TemplateInstance templateInstance) {
    this.submission = submission;
    this.templateInstance = templateInstance;
    this.setSubmissionTime(new Date());
  }
}
