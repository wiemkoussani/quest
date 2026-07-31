package com.africinvest.erp.domain.committee;

import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.Date;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.envers.Audited;

@Entity
@Getter
@Setter
@Audited
public class CommitteeParticipant {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  private AIUser user;

  @Column
  private boolean permanent;

  @Column
  private Date creationDate = new Date();

  @ManyToOne
  private CommitteeMeeting committee;

  public CommitteeParticipant(AIUser user, boolean permanent, CommitteeMeeting committee) {
    this.user = user;
    this.permanent = permanent;
    this.committee = committee;
  }

  public CommitteeParticipant() {
  }
}
