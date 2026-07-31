package com.africinvest.erp.domain.committee;

import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.List;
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
public class Signature {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToOne
  private AIUser permanentMember;

  @Column
  private Boolean voting;

  @Column
  private String privateEquityTitle;

  @Column
  private String comments;

  @Column
  private String signature;

  @Column
  private Boolean approved;

  @ManyToOne
  private CommitteeMeeting committee;

  @ManyToOne
  private Parameter executiveCommitteeTitle;

  @OneToMany
  private List<DealSignatureAndApproval> dealSignatureAndApprovals;

  public Signature(AIUser permanentMember, CommitteeMeeting committee) {
    this.permanentMember = permanentMember;
    this.committee = committee;
  }

  public Signature() {
  }

}
