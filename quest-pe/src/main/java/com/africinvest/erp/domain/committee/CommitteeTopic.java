package com.africinvest.erp.domain.committee;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Table(name = "committee_topic")
@Audited
@Getter
@Setter
public class CommitteeTopic {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private String topic;

  @Column
  private String description;

  //to be deleted
   /* @ManyToOne
    private CommitteeMeeting committeeMeeting;
*/
  @ManyToMany(targetEntity = CommitteeMeeting.class, mappedBy = "topics")
  private List<CommitteeMeeting> committeeMeetings = new ArrayList<>();

  //to be deleted
   /* @OneToOne(mappedBy = "committeeTopic")
    private CommitteeFollowUp committeeFollowUp;*/

  @OneToMany(targetEntity = ActionFollowUp.class, mappedBy = "committeeTopic")
  private List<ActionFollowUp> actionsFollowUp = new ArrayList<>();

  @OneToMany(targetEntity = ConditionFollowUp.class, mappedBy = "committeeTopic")
  private List<ConditionFollowUp> conditionsFollowUp = new ArrayList<>();

  @OneToMany(targetEntity = CommitteeFollowUp.class, mappedBy = "committeTopic")
  private List<CommitteeFollowUp> committeeFollowUps = new ArrayList<>();

  @ManyToOne
  private Company relatedTo;

  @ManyToOne
  private Deal deal;

  public CommitteeTopic() {
  }
   /* public CommitteeMeeting getCommitteeMeeting() {
        return committeeMeeting;
    }

    public void setCommitteeMeeting(CommitteeMeeting committeeMeeting) {
        this.committeeMeeting = committeeMeeting;
    }*/

    /*public CommitteeFollowUp getCommitteeFollowUp() {
        return committeeFollowUp;
    }

    public void setCommitteeFollowUp(CommitteeFollowUp committeeFollowUp) {
        this.committeeFollowUp = committeeFollowUp;
    }*/
}
