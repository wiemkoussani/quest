package com.africinvest.erp.domain.receivable;

import com.africinvest.erp.domain.accessRights.OwnedEntityDealOrFundRelated;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.fund.CapitalCallAndDist;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundCashflow;
import com.africinvest.erp.domain.mailing.MailingMergeTags;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.service.mailing.MergeMailingTagReplacement;
import com.africinvest.utils.constants.DateFormatConstants;
import java.text.SimpleDateFormat;
import java.util.*;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
@NamedEntityGraph(name = "Receivable.detail",
    attributeNodes = {
        @NamedAttributeNode("beneficiary")
    })
public class Receivable implements OwnedEntityDealOrFundRelated, MergeMailingTagReplacement {

  @Column
  private Double amount;

  @ManyToOne
  private Currency currency;

  @Column(columnDefinition = "TEXT")
  private String description;

  @Deprecated
  @ManyToOne(fetch = FetchType.LAZY)
  private Company company;

  @ManyToOne(fetch = FetchType.LAZY)
  private AfricinvestEntity beneficiary;

  @ManyToOne
  private Fund fund;

  @ManyToOne
  private AfricinvestEntity payer;

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Date invoiceDate;

  @Column
  private Boolean paid;

  @Column
  private Date paymentDate;

  @ManyToOne
  private Parameter type;

  @Column
  private Boolean validated;

  @Column(columnDefinition = "boolean default false")
  private boolean payable;

  @OneToOne(targetEntity = FundCashflow.class)
  private FundCashflow cashflow;

  @OneToOne(targetEntity = CapitalCallAndDist.class)
  private CapitalCallAndDist capitalCallAndDist;


  @Column(columnDefinition = "boolean default false")
  private Boolean withReminder;

  @Column
  private Integer reminderBefore;

  @Column
  private String calendarEventUID;

  @Column
  private Integer calendarEventSequence = 0;

  @ManyToOne
  private Deal deal;

  @Override
  public boolean equals(Object obj) {
    if (obj instanceof Receivable receivable) {
      if (receivable.getId().equals(this.getId())) {
        return true;
      }
    }
    return false;

  }

  @Override
  public Set<AfricinvestEntity> getOwnersSet() {
    Set<AfricinvestEntity> owners = new HashSet<>();
    if (fund != null && fund.getFundOwners() != null) {
      owners.addAll(fund.getFundOwners());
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
    }
    return funds;
  }

  @Override
  public String replaceTag(MailingMergeTags mergeTag) {
    if (mergeTag.getTagName().equals("receivableType")) {
      return getType().getValue();
    }
    if (mergeTag.getTagName().equals("amount")) {
      return getAmount() != null ? getAmount().toString() : "-";
    }
    if (mergeTag.getTagName().equals("currency")) {
      return getCurrency() != null ? getCurrency().getName() : "-";
    }
    if (mergeTag.getTagName().equals("paymentDate")) {
      return getPaymentDate() != null ? new SimpleDateFormat(DateFormatConstants.YEAR_MONTH_DAY).format(getPaymentDate()) : "_";
    }
    if (mergeTag.getTagName().equals("invoiceDate")) {
      return getInvoiceDate() != null ? new SimpleDateFormat(DateFormatConstants.YEAR_MONTH_DAY).format(getInvoiceDate()) : "_";
    }
    if (mergeTag.getTagName().equals("receiver")) {
      return getBeneficiary() != null && getBeneficiary().getSummary() != null ? getBeneficiary().getSummary().getName() : "_";
    }
    if (mergeTag.getTagName().equals("payer")) {
      return getPayer() != null && getPayer().getSummary() != null ? getPayer().getSummary().getName() : "_";
    }

    return "";
  }
}
