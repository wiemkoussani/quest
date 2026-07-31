package com.africinvest.erp.domain.deal;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.investor.BankAccount;
import com.africinvest.erp.domain.shareholding.Shareholder;
import com.africinvest.erp.domain.shareholding.ShareholdingEntity;
import com.africinvest.erp.domain.shareholding.ShareholdingEvent;
import com.africinvest.erp.domain.shareholding.ShareholdingSPV;
import com.africinvest.erp.domain.shareholding.ShareholdingSPVStats;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class SPV extends AfricinvestEntity implements ShareholdingEntity {

  // @Id
  // @GeneratedValue(generator = "increment")
  // @GenericGenerator(name = "increment", strategy = "increment")
  // private Long id;

  @OneToMany(targetEntity = Deal.class, mappedBy = "spv")
  private List<Deal> deals;

  @OneToOne(targetEntity = ShareholdingSPVStats.class, fetch = FetchType.LAZY)
  private ShareholdingSPVStats shareholdingSpvStats;

  @Column
  private String legalName;

  @Column
  private String shortName;

  @Column
  private boolean active;

  @Column
  private Date creationDate;

  @Column
  private String juridiction;

  @Column
  private String address;

  @OneToMany(orphanRemoval = true, mappedBy = "spv")
  private List<FinancialSPV> financialsSpv;

  //deprecated
  @OneToMany(targetEntity = ShareholdingSPV.class, mappedBy = "spv")
  private List<ShareholdingSPV> shareholdingsSPV;

  @Column(columnDefinition = "TEXT")
  private String object;

  @ManyToMany
  @JoinTable(name = "SPV_DIRECTORS", joinColumns = @JoinColumn(name = "SPV_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "DIRECTOR_ID", referencedColumnName = "id"))
  private List<AfricinvestEntitySummary> directors;

  @ManyToMany
  @JoinTable(name = "SPV_AUTHORIZED_SIGNATORIES", joinColumns = @JoinColumn(name = "SPV_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "AUTHORIZED_SIGNATORIES_ID", referencedColumnName = "id"))
  private List<AfricinvestEntitySummary> authorizedSignatories;

  @Column(columnDefinition = "TEXT")
  private String localAdministratorRole;

  @ManyToMany(targetEntity = AfricinvestEntity.class)
  @JoinTable(name = "SPV_NAMES_SIGNATORIES_ON_BANK_ACCOUNTS", joinColumns = @JoinColumn(name = "SPV_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "NAME_SIGNATORIES_ID", referencedColumnName = "id"))
  private List<AfricinvestEntity> namesSignatoriesOnBankAccounts;

  @Column(columnDefinition = "TEXT")
  private String descriptionSignatureRule;

  @OneToMany(targetEntity = BankAccount.class, mappedBy = "spv")
  private List<BankAccount> bankAccounts;

  @OneToMany(targetEntity = Document.class, cascade = {CascadeType.ALL})
  private List<Document> documents;

  @Column(columnDefinition = "boolean default false")
  private boolean underOurControl;

  @Column
  private String typeOfLicense;

  @ManyToMany(targetEntity = AfricinvestEntity.class)
  @JoinTable(name = "SPV_INTERNAL_MANAGERS", joinColumns = @JoinColumn(name = "SPV_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "MANAGER_ID", referencedColumnName = "id"))
  private List<AfricinvestEntity> internalManagers;

  @OneToMany(mappedBy = "spv")
  private List<Shareholder> shareholders;

  @OneToMany(mappedBy = "spv")
  private List<ShareholdingEvent> shareholdingEvents;

  public SPV() {
    this.deals = new ArrayList<Deal>();
    this.directors = new ArrayList<AfricinvestEntitySummary>();
    this.authorizedSignatories = new ArrayList<AfricinvestEntitySummary>();
    this.namesSignatoriesOnBankAccounts = new ArrayList<AfricinvestEntity>();
    this.bankAccounts = new ArrayList<BankAccount>();
    this.documents = new ArrayList<Document>();
    this.financialsSpv = new ArrayList<FinancialSPV>();
    this.shareholdingsSPV = new ArrayList<ShareholdingSPV>();
    this.internalManagers = new ArrayList<AfricinvestEntity>();
    this.shareholders = new ArrayList<>();
    this.shareholdingEvents = new ArrayList<>();
  }

  public List<Shareholder> getShareholders(String name) {
    return shareholders;
  }

  public void setShareholders(List<Shareholder> shareholders, String name) {
    this.shareholders = shareholders;
  }

  public List<ShareholdingEvent> getShareholdingEvents(String name) {
    return shareholdingEvents;
  }

  public void setShareholdingEvents(List<ShareholdingEvent> shareholdingEvents, String name) {
    this.shareholdingEvents = shareholdingEvents;
  }

}
