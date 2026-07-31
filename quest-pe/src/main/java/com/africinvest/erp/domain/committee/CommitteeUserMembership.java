package com.africinvest.erp.domain.committee;

import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class CommitteeUserMembership {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToOne
  private AIUser user;

  @Column
  private boolean permanent;

  @Column
  private boolean voting;

  @ManyToOne
  private CommitteeMembership membership;

  @ManyToOne
  private Parameter executiveCommitteeTitle;

  public CommitteeUserMembership() {
  }

  public CommitteeUserMembership(AIUser user) {
    this.user = user;
  }
}
