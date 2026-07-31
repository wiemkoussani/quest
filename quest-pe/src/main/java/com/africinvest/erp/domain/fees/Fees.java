package com.africinvest.erp.domain.fees;

import com.africinvest.erp.domain.accessRights.OwnedEntityDealOrFundRelated;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.InvoiceStatusEnum;
import jakarta.persistence.*;
import java.util.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class Fees implements OwnedEntityDealOrFundRelated {

  @ManyToOne(fetch = FetchType.LAZY)
  private AfricinvestEntity advisor;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private InvoiceStatusEnum amountToBeReInvoiced;

  @Column
  private Double approvedBudgetInLcy;

  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter classification;

  @Column
  private Date creationDate;

  @ManyToOne(fetch = FetchType.LAZY)
  private Currency currency;

  @Column
  private Date date;

  @ManyToOne(fetch = FetchType.LAZY)
  private Deal deal;

  @Column
  private String description;

  @OneToMany(orphanRemoval = true)
  private List<Document> documents = new ArrayList<>();

  @OneToMany(fetch = FetchType.LAZY)
  private List<FeesHistory> history = new ArrayList<>();

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Deprecated
  @ManyToOne(fetch = FetchType.LAZY)
  private AfricinvestEntity provider;

  @ManyToMany(targetEntity = AfricinvestEntity.class)
  @JoinTable(name = "FEES_PROVIDERS", joinColumns = @JoinColumn(name = "FEES_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "PROVIDER_ID", referencedColumnName = "id"))
  private List<AfricinvestEntity> providers = new ArrayList<>();

  @OneToMany
  private List<PaymentDetail> paymentDetails = new ArrayList<>();


  @Column
  private String scopeOfServices;

  @Column
  private Date contractSigningDate;

  @Column
  private Double estimatedBudget;

  @ManyToOne(fetch = FetchType.LAZY)
  private Parameter subType;

  @ManyToOne(fetch = FetchType.LAZY)
  private Fund fund;

  @Override
  public Set<AfricinvestEntity> getOwnersSet() {
    Set<AfricinvestEntity> owners = new HashSet<>();
    if (deal != null) {
      owners.addAll(deal.getDealOwners());
      if (deal.getFirstInvestment() != null && deal.getFirstInvestment().getInvestmentEntity() != null) {
        owners.addAll(deal.getFirstInvestment().getInvestmentEntity().getFundOwners());
      }
    }
    return owners;
  }

  @Override
  public List<Deal> getDeals() {
    List<Deal> deals = new ArrayList<>();
    if (deal != null) {
      deals.add(deal);
    }
    return deals;
  }

  @Override
  public List<Fund> getFunds() {
    List<Fund> funds = new ArrayList<>();
    if (fund != null) {
      funds.add(fund);
      return funds;
    }
    if (deal != null) {
      if (deal.getFirstInvestment() != null && deal.getFirstInvestment().getInvestmentEntity() != null) {
        funds.add(deal.getFirstInvestment().getInvestmentEntity());
      }
    }
    return funds;
  }
}
