package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.domain.document.Document;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class ChecklistData {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)

  private Long id;

  @Column(name = "submission", columnDefinition = "TEXT")
  private String submission;

  @ManyToOne
  private ChecklistInstance checklistInstance;

  @ManyToOne
  @JoinColumn(name = "WORKFLOW_INSTANCE_ID")
  private WorkflowInstance workflowInstance;

  @Column
  private Date submissionTime;

  @OneToMany(orphanRemoval = true)
  private List<Document> documents;

  public ChecklistData() {
    this.documents = new ArrayList<>();
  }
}
