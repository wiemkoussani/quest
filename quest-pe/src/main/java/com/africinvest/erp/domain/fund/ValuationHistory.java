package com.africinvest.erp.domain.fund;

import com.africinvest.erp.domain.accessRights.OwnedEntityDealOrFundRelated;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.deal.Deal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Audited
@Entity
@Getter
@Setter
public class ValuationHistory implements OwnedEntityDealOrFundRelated {

  @Column
  private Date calculationDate;

  @Column
  private Double distributed;

  @Column
  private Float dpi;

  @ManyToOne
  private Fund fund;

  @Column
  private Double fairValue;

  @Column
  private Double grossIrr;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Double netIrrAfterCarried;

  @Column
  private Double netIrr;

  @Column
  private Double otherAssets;

  @Column
  private Double otherLiabilities;

  @Column
  private Double paidIn;

  @Column
  private Float rvpi;

  @Column
  private Double residualValue;

  @Column
  private Double totalValue;

  @Column
  private Float tvpi;

  @Column
  private Double totalCommitted;

  @Column
  private Double navAL;

  @Column
  private Double remainingAvailbleForDrowdown;

  @Column
  private Double investedInPortfolioCompanies;

  @Column
  private Double additionalCommitmentToPortfolioCompanies;

  @Column
  private Double totalInvestedInPortfolioCompanies;

  @Column
  private Double netCapitalContributed;

  @Column
  private Double additionalPlannedForFollowOnInvestments;

  @Column
  private Double netOperatingExpenses;

  @Column
  private Double realizedPortfolioGainsLosses;

  @Column
  private Double unrealizedPortfolioGainsLosses;

  @Column
  private Double navPTF;

  @Column
  private Double contignementLiabilities;

  @Override
  public Set<AfricinvestEntity> getOwnersSet() {
    return null;
  }

  @Override
  public List<Deal> getDeals() {
    return null;
  }

  @Override
  public List<Fund> getFunds() {
    List<Fund> funds = new ArrayList<>();
    if (fund != null) {
      funds.add(fund);
    }
    return funds;
  }
}
