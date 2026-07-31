package com.africinvest.erp.domain.grantManagement;

import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.mailing.MailingMergeTags;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantTypeEnum;
import com.africinvest.erp.service.mailing.MergeMailingTagReplacement;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.*;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@Getter
@Setter
@NoArgsConstructor
public class FtiGrant implements MergeMailingTagReplacement {

  @Id
  @GeneratedValue(
      generator = "GrantSequence",
      strategy = GenerationType.SEQUENCE
  )
  @SequenceGenerator(
      name = "GrantSequence",
      allocationSize = 10
  )
  protected Long id;

  @Column
  private String benefitGrantDecisionNumber;

  @OneToOne
  private InvestmentPlan investmentPlan;

  @OneToOne
  private FinancialPlan financialPlan;

  @ManyToOne
  private Contact promoter;

  @ManyToOne
  private Project project;

  private Double amount;

  private GrantTypeEnum benefitName;

  private GrantStatusEnum status;

  @OneToMany(fetch = FetchType.LAZY)
  private List<Document> documents = new ArrayList<>();

  @OneToOne
  private GrantTeam team;

  @OneToMany(fetch = FetchType.LAZY)
  private Set<UnlockRequestHistory> unlockRequestHistory = new HashSet<>();

  @ElementCollection(fetch = FetchType.LAZY)
  private Set<Date> firstRequestInitiationDays = new HashSet<>();

  @ElementCollection(fetch = FetchType.LAZY)
  private Set<Date> secondRequestInitiationDays = new HashSet<>();

  @ElementCollection(fetch = FetchType.LAZY)
  private Set<Date> finishDays = new HashSet<>();


  private Double firstSliceAmount;

  private Double secondSliceAmount;

  private String folderName;

  public FtiGrant(FtiGrant ftiGrant) {
    this.benefitGrantDecisionNumber = ftiGrant.benefitGrantDecisionNumber;
    this.investmentPlan = ftiGrant.investmentPlan;
    this.financialPlan = ftiGrant.financialPlan;
    this.promoter = ftiGrant.promoter;
    this.project = ftiGrant.project;
    this.amount = ftiGrant.amount;
    this.benefitName = ftiGrant.benefitName;
    this.status = ftiGrant.status;
    this.documents = ftiGrant.documents;
    this.team = ftiGrant.team;
    this.unlockRequestHistory = ftiGrant.unlockRequestHistory;
    this.firstRequestInitiationDays = ftiGrant.firstRequestInitiationDays;
    this.secondRequestInitiationDays = ftiGrant.secondRequestInitiationDays;
    this.finishDays = ftiGrant.finishDays;
    this.firstSliceAmount = ftiGrant.firstSliceAmount;
    this.secondSliceAmount = ftiGrant.secondSliceAmount;
    this.folderName = ftiGrant.folderName;
  }

  @Override
  public String replaceTag(MailingMergeTags mergeTag) {
    if (mergeTag.getTagName().equals("companyName")) {
      return project.getCompany().getName();
    }
    if (mergeTag.getTagName().equals("primeCategory")) {
      return benefitName.value;
    }
    if (mergeTag.getTagName().equals("doa")) {
      return benefitGrantDecisionNumber;
    }
    return "";
  }
}
