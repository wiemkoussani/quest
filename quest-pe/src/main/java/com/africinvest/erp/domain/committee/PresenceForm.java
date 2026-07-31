package com.africinvest.erp.domain.committee;

import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.ArrayList;
import java.util.List;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class PresenceForm {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToOne
  private AIUser nonPermanentMember;

  @Column
  private String privateEquityTitle;

  @Column
  private String topic;

  @Column
  private String signature;

  @ManyToOne
  private CommitteeMeeting committee;

  @OneToMany(targetEntity = PresenceFormTopic.class, mappedBy = "presenceForm", cascade = {
      CascadeType.REMOVE})
  private List<PresenceFormTopic> topics = new ArrayList<>();

  public PresenceForm() {
  }

  public PresenceForm(AIUser nonPermanentMember, CommitteeMeeting committee) {
    this.nonPermanentMember = nonPermanentMember;
    this.committee = committee;
  }
}
