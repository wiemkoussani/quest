package com.africinvest.erp.domain.task;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.followUp.FollowUp;
import com.africinvest.erp.domain.rbac.DynamicRoleBasedAccessConfiguration;
import com.africinvest.erp.domain.rbac.FundDocumentAccessConfig;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.RelationTargetAuditMode;

@Entity
@Audited
@Getter
@Setter
public class ManualTask extends Task {

  @ManyToMany
  @JoinTable(name = "MANUALTASK_ASSIGNEES", joinColumns = @JoinColumn(name = "MANUALTASK_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "ASSIGNEE_ID", referencedColumnName = "id"))
  private List<AIUser> assignees;

  @ManyToOne
  private AfricinvestEntity relatedEntity;

  @ManyToOne
  private Deal relatedDeal;

  @ManyToOne
  private Document relatedDocument;

  @OneToMany(fetch = FetchType.LAZY)
  private List<Document> documents;

  @OneToOne
  private DynamicRoleBasedAccessConfiguration relatedAccessRightConfiguration;

  @OneToOne
  private FundDocumentAccessConfig documentAccessConfig;

  @Audited(targetAuditMode = RelationTargetAuditMode.NOT_AUDITED)
  @ManyToOne
  private FollowUp followUp;

  public ManualTask() {
    this.assignees = new ArrayList<AIUser>();
    this.documents = new ArrayList<Document>();
  }
}
