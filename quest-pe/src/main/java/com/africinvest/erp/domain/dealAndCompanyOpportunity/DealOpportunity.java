package com.africinvest.erp.domain.dealAndCompanyOpportunity;


import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.*;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.DealOpportunityStatusEnum;
import com.africinvest.erp.enumerations.DealTypeEnum;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;

@Getter
@Setter
@Entity
public class DealOpportunity {

  @ManyToOne(fetch = FetchType.LAZY)
  private CompanyOpportunity companyOpportunity;

  @Enumerated(EnumType.STRING)
  private DealOpportunityStatusEnum statusOpportunity;

  private Double ticketSizeLCY;

  @ManyToOne(fetch = FetchType.LAZY)
  private Company sicarCompany;

  @ManyToOne(fetch = FetchType.LAZY)
  private Deal validateDeal;


  @Column
  private Date asOfDate;


  @Column
  private Date creationDate;

  @Column
  private Boolean confidential;

  @ManyToOne(fetch = FetchType.LAZY)
  private Currency currency;

  @Column
  private Double coInvEqLcy;

  @Column
  private String coInvDescriptionApprovedTransaction;

  @Column
  private Double coInvQuasiEqLcy;

  @Column
  private Double coInvEqFcy;

  @Column
  private Double coInvQuasiEqFcy;

  @Column(columnDefinition = "TEXT")
  private String comments;

  @Column
  private Boolean coInvIcApproval;

  @Column
  private Date coInvIcApprovalDate;


  @Column(columnDefinition = "TEXT")
  private String descriptionApprovedTransaction;


  @Column
  private Double eqLcy;

  @Column
  private Double eqFcy;


  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
  private InvestmentEntity firstInvestment;

  @OneToOne(cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
  private InvestmentEntity secondInvestment;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Boolean icApproval;

  @Column
  private Date icApprovalDate;

  @Column
  private DealTypeEnum investmentType;

  @ManyToOne(fetch = FetchType.LAZY)
  private InvestmentTypeParameter investmentTypeParameter;

  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter investmentTypeEkuity;


  @Column
  private String kpis;

  @Column(columnDefinition = "TEXT")
  private String loanAgr;

  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter operationType;

  @Column
  private Double premoneyEval;

  @Column
  private Double postmoneyEval;


  @Column
  private Double priceEarning;

  @Column
  private Double priceToBook;


  @Column
  private Double quasiEqLcy;

  @Column
  private Double quasiEqFcy;

  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter quality;

  @Deprecated
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter sourceType;

  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter subStatus;


  @Column(columnDefinition = "TEXT")
  private String shareholdersAgr;

  @Deprecated
  @Column
  private String sourceName;

  @Column
  private Double sales;


  @Column(columnDefinition = "TEXT")
  private String soughtTransaction;

  @Column
  private String sourcingContext;


  @Column(columnDefinition = "TEXT")
  private String useOfFunds;


  @Column(columnDefinition = "TEXT")
  private String investmentThesis;

  @Column(columnDefinition = "TEXT")
  private String impactThesis;

  @Column(columnDefinition = "TEXT")
  private String identifiedRisk;

  @Column
  private Boolean cashIn;

  @Column
  private Boolean cashOut;

  @Column
  private Double cashInAmount;

  @Column
  private Double cashOutAmount;

  @Column
  private Date investmentDate;

  @Column
  private Date exitValoDate;

  @ManyToOne(fetch = FetchType.LAZY)
  private SPV spv;


  @Deprecated
  @ManyToOne(fetch = FetchType.LAZY)
  private AfricinvestEntity source;


  @OneToMany(cascade = CascadeType.ALL)
  private Set<DealSource> dealSources;


  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter investmentTypeParam;


  @OneToMany(targetEntity = IcApproval.class, mappedBy = "dealOpportunity")
  private List<IcApproval> icApprovals = new ArrayList<>();

  private String investmentProfile;


  @ManyToOne
  private Parameter investmentRange;

  @OneToMany(targetEntity = MainTerm.class, mappedBy = "dealOpportunity")
  private List<MainTerm> mainTerms = new ArrayList<>();

  @OneToMany(targetEntity = KeyFigures.class, mappedBy = "dealOpportunity", orphanRemoval = true)
  private List<KeyFigures> keyFigures = new ArrayList<>();


  @OneToMany(targetEntity = DealDynamicParameter.class, mappedBy = "dealOpportunity")
  private List<DealDynamicParameter> valuationAtEntries = new ArrayList<>();


  @OneToOne(cascade = CascadeType.ALL)
  private SubmittedForm submittedForm;

  @OneToOne(cascade = CascadeType.ALL)
  private SubmittedForm customKeyFigures;

  @OneToOne(cascade = CascadeType.ALL)
  private SubmittedForm customValuationAtEntry;

  @OneToOne(cascade = CascadeType.ALL)
  private SubmittedForm customDealInfo;

  private String allctCrit;

  private Boolean singleCountryInvest;

  private String name;


  private Double exchangeRate;


  public void setCompany(CompanyOpportunity company) {
    this.companyOpportunity = company;
    updateName();
  }

  public void setFirstInvestment(InvestmentEntity firstInvestment) {
    this.firstInvestment = firstInvestment;
    updateName();
  }


  public String getDealName() {
    String dealName = this.getCompanyOpportunity() != null ? this.getCompanyOpportunity().getName() : "";
    if (this.getFirstInvestment() != null) {
      dealName = dealName.concat("_")
          .concat(this.getFirstInvestment().getInvestmentEntity() != null
              ? this.getFirstInvestment().getInvestmentEntity().getShortName()
              : "(Unspecified_Fund)");
    }
    return dealName;
  }

  public String getDealShortName() {
    String dealShortName = this.getCompanyOpportunity().getShortName();

    if (this.getFirstInvestment() != null) {
      dealShortName = dealShortName.concat("_")
          .concat(this.getFirstInvestment().getInvestmentEntity() != null
              ? this.getFirstInvestment().getInvestmentEntity().getShortName()
              : "(Unspecified_Fund)");
    }
    return dealShortName;
  }

  private void updateName() {
    this.name = getDealName();
  }
}


