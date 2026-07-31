package com.africinvest.erp.domain.committee;

import com.africinvest.erp.domain.parameter.Parameter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class CommitteeMembership {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Date creationDate;

  @ManyToOne
  private Parameter committeeMemberType;

  @OneToMany(targetEntity = CommitteeUserMembership.class, mappedBy = "membership")
  private List<CommitteeUserMembership> members;

  public CommitteeMembership() {
    this.members = new ArrayList<CommitteeUserMembership>();
  }

  public CommitteeMembership(Parameter committeeMemberType) {
    this.committeeMemberType = committeeMemberType;
  }

}
