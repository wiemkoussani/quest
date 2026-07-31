package com.africinvest.erp.domain.financialInstrument;

import com.africinvest.erp.domain.accessRights.OwnedEntityDealOrFundRelated;
import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.financialInstrument.specificCharacteristics.Convertible;
import com.africinvest.erp.domain.financialInstrument.specificCharacteristics.Participatory;
import com.africinvest.erp.domain.financialInstrument.specificCharacteristics.Preference;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.enumerations.InstrumentTypeEnum;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;


@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
@Audited
@Getter
@Setter
public class InstrumentInfo implements OwnedEntityDealOrFundRelated {

  @Id
  @GeneratedValue(
      generator = "FinancialStatementSequence",
      strategy = GenerationType.SEQUENCE
  )
  @SequenceGenerator(
      name = "FinancialStatementSequence",
      allocationSize = 10
  )
  protected Long id;

  private String name;

  @ManyToOne
  private Currency currency;

  @ManyToOne
  private Company company;

  @ManyToOne
  private Currency companyCurrency;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private InstrumentTypeEnum instrumentType;

  private String shortCode;

  private Date issueDate = new Date();

  private String comment;

  @OneToMany
  private List<Document> documents;

  @OneToOne(cascade = CascadeType.ALL)
  private Convertible convertible;

  @OneToOne(cascade = CascadeType.ALL)
  private Participatory participatory;

  @OneToOne(cascade = CascadeType.ALL)
  private Preference preference;


  @Override
  public List<Deal> getDeals() {
    List<Deal> deals = new ArrayList<>();
    if (company != null) {
      List<Deal> companyDeals = company.getDeals();
      if (companyDeals != null) {
        deals.addAll(companyDeals);
      }
    }
    return deals;
  }

  @Override
  public List<Fund> getFunds() {
    return List.of();
  }

  @Override
  public Set<AfricinvestEntity> getOwnersSet() {
    return Set.of();
  }
}
