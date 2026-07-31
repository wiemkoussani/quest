package com.africinvest.erp.domain.committee;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.enumerations.CommitteeMembershipTypeEnum;
import java.util.Date;
import jakarta.persistence.*;

import com.africinvest.utils.annotations.RuleEntity;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class CommitteMembership {

  @ManyToOne(fetch = FetchType.LAZY)
  private Company company;

  @Column
  private Date endDate;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Boolean independant;

  @ManyToOne(fetch = FetchType.LAZY)
  private AfricinvestEntity name;

  @ManyToOne
  private AfricinvestEntitySummary nameShortcut;

  @ManyToOne(fetch = FetchType.LAZY)
  private AfricinvestEntity representing;

  @ManyToOne
  private AfricinvestEntitySummary representingShortcut;

  @Column
  private Date startDate;

  @Enumerated
  private CommitteeMembershipTypeEnum type;

  @Column
  private Boolean himself;

  @ManyToOne(fetch = FetchType.LAZY)
  private CommitteeMember committeeMember;

  @OneToOne
  private SubmittedForm submittedForm;

}
