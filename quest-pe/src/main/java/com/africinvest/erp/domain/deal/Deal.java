package com.africinvest.erp.domain.deal;

import com.africinvest.erp.converters.mappers.DealCompanyMapper;
import com.africinvest.erp.domain.accessRights.OwnedEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.SearchHistory;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.dealAndCompanyOpportunity.DealOpportunity;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.mailing.MailingMergeTags;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.OrderedParameter;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.rbac.DynamicRoleBasedAccessConfiguration;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.ProcessInstance;
import com.africinvest.erp.enumerations.DealTypeEnum;
import com.africinvest.erp.enumerations.SubModuleScopeEnum;
import com.africinvest.erp.service.mailing.MergeMailingTagReplacement;
import com.africinvest.utils.annotations.*;
import jakarta.persistence.*;
import java.util.*;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

@Entity
@Audited
@RuleEntity(customFieldScopes = {SubModuleScopeEnum.DEAL_OVERVIEW, SubModuleScopeEnum.KEY_FIGURES, SubModuleScopeEnum.VALUATION_AT_ENTRY,
    SubModuleScopeEnum.OTHER_DEAL_INFO}, converter = @EntityConverter(converterClass = DealCompanyMapper.class, converterFunctionName = "dealToDealGridDto"))
@CalculatedEntity(calculatedValuesClass = DealPortfolioPerformanceHistory.class)
@Getter
@Setter
@NoArgsConstructor
//@EntityListeners(DealListener.class)
public class Deal implements OwnedEntity, MergeMailingTagReplacement {

  @RuleField
  @Column
  private Date asOfDate;

  @RuleField
  @FollowsRule
  @ManyToOne(fetch = FetchType.LAZY)
  private Company company;

  @RuleField
  @ManyToOne(fetch = FetchType.LAZY)
  private Fund coInvestedFund;


  @Column
  private Date creationDate;

  @Deprecated
  @RuleField
  @Column
  private Boolean confidential;

  @RuleField
  @FollowsRule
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

  @OneToOne(fetch = FetchType.LAZY)
  private FollowOnDeal currentFollowOnDeal;

  @OneToMany(targetEntity = FollowOnDeal.class, mappedBy = "parentDeal")
  private List<FollowOnDeal> followOnDeals = new ArrayList<FollowOnDeal>();

  @ManyToOne(fetch = FetchType.LAZY)
  private AIUser dealLead;
  @Deprecated
  @ManyToOne(fetch = FetchType.LAZY)
  private AIUser dealOwner;

  @RuleField(alertRoleField = true)
  @FollowsRule
  @ManyToMany(targetEntity = AIUser.class)
  @JoinTable(name = "DEALS_OWNERS", joinColumns = @JoinColumn(name = "DEAL_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "OWNER_ID", referencedColumnName = "id"))
  private Set<AIUser> dealOwners = new HashSet<>();

  @Column(columnDefinition = "boolean default false")
  private boolean disabled;

  @Deprecated
  @Column
  private String dropboxLink;

  @Column(columnDefinition = "TEXT")
  private String descriptionApprovedTransaction;

  @OneToMany(targetEntity = Document.class)
  private List<Document> documents = new ArrayList<Document>();

  @Column
  private Double eqLcy;

  @Column
  private Double eqFcy;


  @NotAudited
  @OneToOne(fetch = FetchType.LAZY)
  private ExitTerm exitTerm;

  @VirtualField(name = "First ")
  @OneToOne(fetch = FetchType.LAZY, orphanRemoval = true, cascade = CascadeType.PERSIST)
  private InvestmentEntity firstInvestment;

  @Deprecated
  @VirtualField(name = "Second ")
  @OneToOne(fetch = FetchType.LAZY, orphanRemoval = true, cascade = CascadeType.PERSIST)
  private InvestmentEntity secondInvestment;

  @OneToMany(fetch = FetchType.LAZY, orphanRemoval = true, cascade = CascadeType.PERSIST)
  private List<InvestmentEntity> coInvestments = new ArrayList<>();

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Boolean icApproval;

  @Column
  private Date icApprovalDate;

  @Deprecated
  @Column
  private DealTypeEnum investmentType;
  @ManyToOne
  private InvestmentTypeParameter investmentTypeParameter;

  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter investmentTypeEkuity;

  @ManyToMany(targetEntity = Investor.class)
  @JoinTable(name = "DEALS_INTERESTEDLPS", joinColumns = @JoinColumn(name = "DEAL_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "INTERESTEDLPS_ID", referencedColumnName = "id"))
  private List<Investor> interestedLPs = new ArrayList<Investor>();

  /*
   * @OneToMany(targetEntity = Investor.class, mappedBy = "deal") private
   * List<Investor> interestedLPs = new ArrayList<Investor>();
   */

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

  @OneToOne(fetch = FetchType.LAZY, mappedBy = "deal")
  private DealLifeCycle process;

  @Column
  private Double priceEarning;

  @Column
  private Double priceToBook;

  @ManyToOne(fetch = FetchType.LAZY)
  private OrderedParameter hotDeal;

  @Column
  private Double quasiEqLcy;

  @Column
  private Double quasiEqFcy;

  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter quality;

   /* @OneToMany(targetEntity = InvestmentEntity.class, mappedBy = "deal", cascade = {CascadeType.REMOVE})
    private List<InvestmentEntity> relatedInvestments = new ArrayList<InvestmentEntity>();*/

  @Column(columnDefinition = "TEXT")
  private String reasonOfRejection;

  @Column
  private String screeningMemoLink;

  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter subStatus;

  @NotAudited
  @ManyToMany(targetEntity = AfricinvestEntity.class)
  @JoinTable(name = "DEALS_SELLERS", joinColumns = @JoinColumn(name = "DEAL_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "SELLER_ID", referencedColumnName = "id"))
  private Set<AfricinvestEntity> sellers = new HashSet<>();

  @Column(columnDefinition = "TEXT")
  private String shareholdersAgr;

  @Column
  private Double sales;

  @Deprecated
  @Column
  private Double revenue;


  @Deprecated
  @Column
  private Double salaries;

  @Column(columnDefinition = "TEXT")
  private String soughtTransaction;

  @Column
  private String sourcingContext;


  @OneToOne(fetch = FetchType.LAZY)
  private DealTeam team;


  @Column(columnDefinition = "TEXT")
  private String useOfFunds;

  @OneToOne(mappedBy = "deal", cascade = {CascadeType.REMOVE}, fetch = FetchType.LAZY)
  private DealLifeCycle workflow;

  @Column(columnDefinition = "TEXT")
  private String investmentThesis;

  @Column(columnDefinition = "TEXT")
  private String impactThesis;

  @Column(columnDefinition = "TEXT")
  private String identifiedRisk;

  @Column
  private boolean cashIn;

  @Column
  private boolean cashOut;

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

  @RuleField(operators = {"none"})
  @FollowsRule
  @OneToOne(fetch = FetchType.LAZY, mappedBy = "deal", orphanRemoval = true)
  private DynamicLifeCycle dynamicLifeCycle;

  @Deprecated
  @Column
  private String sourceName;

  @Deprecated
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter sourceType;

  @Deprecated
  @ManyToOne(fetch = FetchType.LAZY)
  private AfricinvestEntity source;

  @NotAudited
  @OneToMany(cascade = CascadeType.ALL)
  private Set<DealSource> dealSources = new HashSet<>();

  @ManyToOne
  private AIUser associate;

  @ManyToOne
  private AIUser analyst;

  @Column
  private Double ticketSize;

  @Column
  private Double transaction;

  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter investmentTypeParam;

  @OneToOne(fetch = FetchType.LAZY, orphanRemoval = true)
  private DynamicDealTeam dynamicDealTeam;

  @OneToMany(mappedBy = "deal")
  private List<ProcessInstance> processInstances;

  @RuleField(operators = {"none"})
  @FollowsRule
  @OneToMany(targetEntity = IcApproval.class, mappedBy = "deal")
  private List<IcApproval> icApprovals = new ArrayList<IcApproval>();

  private String investmentProfile;

  @OneToMany(targetEntity = OtherDealParameter.class, mappedBy = "deal")
  private List<OtherDealParameter> otherDealParameters = new ArrayList<OtherDealParameter>();

  @OneToMany(targetEntity = Stakeholder.class, mappedBy = "deal")
  private List<Stakeholder> stakeholders = new ArrayList<Stakeholder>();

  @ManyToOne
  private Parameter investmentRange;

  @OneToMany(targetEntity = MainTerm.class, mappedBy = "deal")
  private List<MainTerm> mainTerms = new ArrayList<MainTerm>();

  @RuleField(operators = {"none"})
  @FollowsRule
  @OneToMany(targetEntity = KeyFigures.class, mappedBy = "deal")
  @Deprecated
  private List<KeyFigures> keyFigures = new ArrayList<KeyFigures>();

  @OneToOne
  private SubmittedForm customKeyFigures;

  @OneToOne
  private SubmittedForm customValuationAtEntry;

  @OneToOne
  private SubmittedForm customDealInfo;

  @NotAudited
  @OneToMany(targetEntity = DealDynamicParameter.class, mappedBy = "deal")
  private List<DealDynamicParameter> valuationAtEntries = new ArrayList<DealDynamicParameter>();

  @OneToOne(mappedBy = "relatedDeal", fetch = FetchType.LAZY)
  private DynamicRoleBasedAccessConfiguration dynamicRoleBasedAccessConfiguration;

  @Deprecated
  @Column
  private Double held;

  @NotAudited
  @OneToMany(targetEntity = HeldHistory.class, mappedBy = "deal")
  private List<HeldHistory> heldHistories = new ArrayList<>();

  @Lob
  private String officersAndDirectorsInfo;

  private Double investmentOpportunityEquityValue;

  private Double ticketSizeLCY;

  @OneToOne
  private SubmittedForm submittedForm;

  private String allctCrit;

  private Boolean singleCountryInvest;

  @Deprecated
  private String name;
  @Column
  private boolean auditField = false;

  private Double exchangeRate;
  @OneToMany(mappedBy = "validateDeal")
  @NotAudited
  private List<DealOpportunity> dealOpportunities = new ArrayList<>();


  @NotAudited
  @OneToMany(mappedBy = "deal", fetch = FetchType.LAZY, cascade = CascadeType.REMOVE)
  private List<SearchHistory> searchHistories = new ArrayList<>();

  @NotAudited
  @OneToMany(mappedBy = "deal", cascade = CascadeType.REMOVE)
  private Set<DealPortfolioPerformanceHistory> dealPortfolioPerformanceHistories;

  public Deal(Long id, Company company, InvestmentEntity firstInvestment,
      Currency currency, InvestmentTypeParameter investmentTypeParameter,
      DynamicLifeCycle dynamicLifeCycle, String soughtTransaction,
      Boolean confidential) {
    this.id = id;
    this.company = company;
    this.firstInvestment = firstInvestment;
    this.dynamicLifeCycle = dynamicLifeCycle;
    this.investmentTypeParameter = investmentTypeParameter;
    this.currency = currency;
    this.soughtTransaction = soughtTransaction;
    this.confidential = false;
  }

  public void setCompany(Company company) {
    this.company = company;
    updateName();
  }

  public void setFirstInvestment(InvestmentEntity firstInvestment) {
    this.firstInvestment = firstInvestment;
    updateName();
  }

  public void setCoInvestments(List<InvestmentEntity> coInvestments) {
    this.coInvestments = coInvestments;
    updateName();
  }

  public String getDealName() {
    String dealName = this.getCompany() != null ? this.getCompany().getName() : "";
    if (this.getFirstInvestment() != null) {
      dealName = dealName.concat("_").concat(
          this.getFirstInvestment().getInvestmentEntity() != null ? this.getFirstInvestment().getInvestmentEntity().getShortName()
              : "(Unspecified_Fund)");
    }
    for (InvestmentEntity coInvestment : this.getCoInvestments()) {
      dealName = dealName.concat("_")
          .concat(coInvestment.getInvestmentEntity().getShortName());
    }
    return dealName;
  }

  public String getDealShortName() {
    String dealShortName = this.getCompany().getShortName();

    if (this.getFirstInvestment() != null) {
      dealShortName = dealShortName.concat("_").concat(
          this.getFirstInvestment().getInvestmentEntity() != null ? this.getFirstInvestment().getInvestmentEntity().getShortName()
              : "(Unspecified_Fund)");
    }
    for (InvestmentEntity coInvestment : this.getCoInvestments()) {
      if (this.getCompany() != null && this.getCompany().getCompanyOpportunities().isEmpty()) {
        dealShortName = dealShortName.concat("_")
            .concat(coInvestment.getInvestmentEntity().getShortName());

      }
    }
    return dealShortName;
  }

  public void addProcessInstance(ProcessInstance processInstance) {
    this.processInstances.add(processInstance);
  }

  @Override
  public Deal clone() {

    Deal deal = new Deal();
    deal.setId(null);
    deal.setInvestmentTypeParameter(investmentTypeParameter);
    deal.setCompany(company);
    deal.setSourceType(sourceType);
    deal.setSourceName(sourceName);
    deal.setSubStatus(subStatus);
    deal.setCreationDate(creationDate);
    deal.setConfidential(confidential);
    deal.setTeam(team);
    deal.setDealLead(dealLead);
    // deal.setInvestments(new DealInvestments());
    deal.setQuality(quality);
    deal.setCurrency(currency);
    deal.setHotDeal(hotDeal);
    deal.setUseOfFunds(useOfFunds);
    deal.setSoughtTransaction(soughtTransaction);
    deal.setSourcingContext(sourcingContext);
    deal.setReasonOfRejection(reasonOfRejection);
    deal.setDropboxLink(dropboxLink);
    deal.setSellers(new HashSet<>(sellers));
    deal.setKpis(kpis);
    deal.setInterestedLPs(new ArrayList<Investor>(interestedLPs));
    deal.setShareholdersAgr(shareholdersAgr);
    deal.setLoanAgr(loanAgr);
    deal.setEqLcy(eqLcy);
    deal.setQuasiEqLcy(quasiEqLcy);
    deal.setEqFcy(eqFcy);
    deal.setQuasiEqFcy(quasiEqFcy);
    deal.setDescriptionApprovedTransaction(descriptionApprovedTransaction);
    deal.setPremoneyEval(premoneyEval);
    deal.setPostmoneyEval(postmoneyEval);
//    deal.setSalaries(salaries);
    deal.setComments(comments);
    deal.setPriceEarning(priceEarning);
    deal.setPriceToBook(priceToBook);
    deal.setAsOfDate(asOfDate);
    deal.setOperationType(operationType);
    deal.setIcApproval(icApproval);
    deal.setIcApprovalDate(icApprovalDate);
    deal.setCoInvIcApproval(coInvIcApproval);
    deal.setCoInvIcApprovalDate(coInvIcApprovalDate);
    deal.setCoInvEqLcy(coInvEqLcy);
    deal.setCoInvEqFcy(coInvEqFcy);
    deal.setCoInvQuasiEqLcy(coInvQuasiEqLcy);
    deal.setCoInvQuasiEqFcy(coInvQuasiEqFcy);
    deal.setCoInvDescriptionApprovedTransaction(coInvDescriptionApprovedTransaction);
    deal.setIdentifiedRisk(identifiedRisk);
    deal.setInvestmentThesis(investmentThesis);
    deal.setCashIn(cashIn);
    deal.setCashOut(cashOut);
    deal.setCashInAmount(cashInAmount);
    deal.setCashOutAmount(cashOutAmount);
    deal.setExchangeRate(exchangeRate);
    deal.setDealOwners(new HashSet<>(dealOwners));
    deal.setImpactThesis(impactThesis);
    deal.setInvestmentRange(investmentRange);
    deal.setSingleCountryInvest(singleCountryInvest);
    deal.setAllctCrit(allctCrit);
    return deal;
  }

  private void updateName() {
    this.name = getDealName();
  }

  @Override
  public Set<AfricinvestEntity> getOwnersSet() {
    return new HashSet<>(dealOwners);
  }

  @Override
  public String replaceTag(MailingMergeTags mergeTag) {
    if (mergeTag.getTagName().equals("dealName")) {
      return getDealName();
    }
    return "";
  }

  public List<Fund> getCofunds() {
    return this.coInvestments.stream().map(InvestmentEntity::getInvestmentEntity).collect(Collectors.toList());
  }
}
