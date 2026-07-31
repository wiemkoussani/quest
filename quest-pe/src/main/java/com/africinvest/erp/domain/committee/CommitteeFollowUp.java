package com.africinvest.erp.domain.committee;

import com.africinvest.erp.domain.company.CommitteeDecisionParameter;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.FollowUpStatusEnum;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.NotFound;
import org.hibernate.annotations.NotFoundAction;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class CommitteeFollowUp {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  //deprecated
  @Column
  private String topic;

  @Column
  private String discussion;

  //deprecated
  @Column
  private String action;

  //deprecated
  @Column
  private String comment;

  //deprecated
  @ManyToOne
  private Company relatedTo;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private FollowUpStatusEnum status;

  @OneToMany
  private List<Document> attachement;

  @ManyToOne
  private CommitteeMeeting committee;

  @ManyToOne
  private CommitteeTopic committeTopic;

  @ManyToOne
  @NotFound(action = NotFoundAction.IGNORE)
  private CommitteeDecisionParameter committeeDecision;

  @ManyToMany
  private List<Parameter> mainReason;

  @Column
  private String detailedReason;

  public CommitteeFollowUp() {
    this.attachement = new ArrayList<Document>();
  }

  public CommitteeFollowUp(CommitteeMeeting committee, CommitteeTopic committeTopic) {
    this.committee = committee;
    this.committeTopic = committeTopic;
  }
}
