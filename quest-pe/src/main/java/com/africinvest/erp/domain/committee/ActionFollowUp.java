package com.africinvest.erp.domain.committee;

import com.africinvest.erp.domain.mailing.MailingMergeTags;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.FollowUpStatusEnum;
import com.africinvest.erp.service.mailing.MergeMailingTagReplacement;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class ActionFollowUp implements MergeMailingTagReplacement {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String action;

  @Column
  private String comment;

  @Column
  private Date initialDeadline;

  @Column
  private Date updatedDeadline;

  @Column(columnDefinition = "text")
  @Enumerated(EnumType.STRING)
  private FollowUpStatusEnum status;

  //deprecated(related to CommitteeTopic)
  @ManyToOne
  private CommitteeFollowUp committeeFollowUp;

  @ManyToOne
  private CommitteeTopic committeeTopic;

  @ManyToMany
  @JoinTable(name = "ACTION_FOLLOW_UP_AIUSER", joinColumns = @JoinColumn(name = "ACTION_FOLLOW_UP_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "AIUSER_ID", referencedColumnName = "id"))
  private List<AIUser> owners = new ArrayList<>();

  @Column
  private Integer reminderBefore;

  public ActionFollowUp() {
  }

  public ActionFollowUp(CommitteeFollowUp committeeFollowUp) {
    this.committeeFollowUp = committeeFollowUp;
  }

  @Override
  public String replaceTag(MailingMergeTags mergeTag) {
    if (mergeTag.getTagName().equals("topic")) {
      return committeeTopic.getTopic();
    }
    return "";
  }
}
