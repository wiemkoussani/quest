package com.africinvest.erp.domain.workflow;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.deal.*;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.OrderedParameter;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import java.util.*;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

@Entity
@Setter
@Getter
@Audited
public class TaskFormDealFields {

  @ManyToOne(fetch = FetchType.LAZY)
  Parameter investmentRange;
  @Column
  String allctCrit;
  Boolean singleCountryInvest;
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;//
  @Column
  private Long dealId;//
  @Column
  private boolean cashIn;//
  @Column
  private boolean cashOut;//
  @Column
  private Double cashInAmount;//
  @Column
  private Double cashOutAmount;  //
  @ManyToMany(targetEntity = AfricinvestEntity.class)
  @JoinTable(name = "DEALS_SELLERS_TASK", joinColumns = @JoinColumn(name = "DEAL_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "SELLER_ID", referencedColumnName = "id"))
  private Set<AfricinvestEntity> sellers = new HashSet<>(); //
  @Column(columnDefinition = "TEXT")
  private String impactThesis;
  @ManyToOne
  private InvestmentTypeParameter investmentType;//
  @ManyToOne(fetch = FetchType.LAZY)
  private Currency currency; //
  @ManyToOne(fetch = FetchType.LAZY)
  private OrderedParameter hotDeal;//
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter quality; //
  @Column(columnDefinition = "TEXT")
  private String useOfFunds; //
  @Column(columnDefinition = "TEXT")
  private String soughtTransaction; //
  @Deprecated
  @OneToOne
  private AfricinvestEntity sourceName; //
  @Deprecated
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter sourceType; //
  @NotAudited
  @OneToMany
  private Set<DealSource> dealSources = new HashSet<>(); //
  @Deprecated
  @ManyToOne(fetch = FetchType.LAZY)
  private AIUser dealOwner; //

  @ManyToMany
  private Set<AIUser> dealOwners = new HashSet<>();

  @Column
  private String sourcingContext;//
  @Column(columnDefinition = "TEXT")
  private String reasonOfRejection;//
  @Column(columnDefinition = "TEXT")
  private String shareholdersAgr;//
  @ManyToMany
  @JoinTable(name = "DEALS_ICAPPROVALS_TASK", joinColumns = @JoinColumn(name = "DEAL_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "ICAPPROVAL_ID", referencedColumnName = "id"))
  private Set<IcApproval> icApprovals = new HashSet<>(); //
  @ManyToMany
  @JoinTable(name = "DEALS_MAINTERMS_TASK", joinColumns = @JoinColumn(name = "FORM_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "MAINTERM_ID", referencedColumnName = "id"))
  private Set<MainTerm> mainTerms = new HashSet<>(); //
  @ManyToOne(fetch = FetchType.LAZY)
  private com.africinvest.erp.domain.parameter.Parameter subStatus; //
  @Column(columnDefinition = "TEXT")
  private String loanAgr; //
  @Column
  private Double eqLcy; //
  @Column
  private Double eqFcy; //
  @Column
  private Double quasiEqLcy; //
  @Column
  private Double quasiEqFcy; //
  @Column
  private Double coInvEqLcy;//
  @Column
  private Double coInvEqFcy;//
  @Column
  private Double coInvQuasiEqLcy; //
  @Column
  private Double coInvQuasiEqFcy; //
  @Column(columnDefinition = "TEXT")
  private String descriptionApprovedTransaction; //
  @Column
  private String coInvDescriptionApprovedTransaction; //
  @Column
  private Double premoneyEval; //
  @Column
  private Double postmoneyEval; //
  @Column
  private Double sales; //

  @Deprecated
  @Column
  private Double revenue; //
  @Deprecated
  @Column
  private Double salaries; //

  @Column
  private Double multipleEbitda; //
  @Column(columnDefinition = "TEXT")
  private String comments; //
  @Column
  private Double priceEarning;//
  @Column
  private Double priceToBook; //
  @Column
  private Date asOfDate;//
  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter operationType; //
  @Column
  private Boolean icApproval; //
  @Column
  private Date icApprovalDate; //
  @Column
  private Boolean coInvIcApproval;//
  @Column
  private Date coInvIcApprovalDate;//
  @OneToMany(targetEntity = Document.class)
  private List<Document> documents = new ArrayList<Document>(); //
  @Column(columnDefinition = "TEXT")
  private String investmentThesis; //
  @Column(columnDefinition = "TEXT")
  private String identifiedRisk;  //
  @ManyToOne(fetch = FetchType.LAZY)
  private SPV spv;
  @OneToOne(fetch = FetchType.LAZY)
  private InvestmentEntity firstInvestment; //
  //  @ManyToOne(fetch = FetchType.LAZY)
//  private Company company; //
  @OneToOne(fetch = FetchType.LAZY)
  private InvestmentEntity secondInvestment;//

  @OneToMany(fetch = FetchType.LAZY)
  private List<InvestmentEntity> coInvestments = new ArrayList<>();

  @ManyToOne(fetch = FetchType.LAZY)
  private AIUser dealLead;
  @Column
  private Boolean confidential;

  //  private Boolean dead;
  // private Boolean hasFollowOn;
  // private Boolean onHold;
  @OneToOne
  private SubmittedForm customKeyFigures;
  @OneToOne
  private SubmittedForm customValuationAtEntry;
  @OneToOne
  private SubmittedForm customDealInfo;
  @OneToOne
  private SubmittedForm customDealOverview;
  @Column
  private String kpis;
  @Column
  private Double exchangeRate;

  public TaskFormDealFields() {
    sellers = new HashSet<>();
  }
}
