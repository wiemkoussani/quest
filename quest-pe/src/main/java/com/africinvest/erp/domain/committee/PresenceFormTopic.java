package com.africinvest.erp.domain.committee;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class PresenceFormTopic {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

   /* @ManyToOne
    private CommitteeMeeting committee;*/

  @Column
  private Boolean signature;

  @Column
  private Boolean approved;

  @Column(columnDefinition = "boolean default false")
  private boolean deleted;

  @ManyToOne
  private CommitteeTopic committeeTopic;

  @ManyToOne
  private PresenceForm presenceForm;

  public PresenceFormTopic() {
  }
}
