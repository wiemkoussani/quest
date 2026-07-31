package com.africinvest.erp.domain.financialInstrument.standardCharacteristics;


import com.africinvest.erp.domain.financialInstrument.InstrumentInfo;
import com.africinvest.erp.enumerations.PeriodicityEnum;
import java.util.Date;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Getter
@Setter
@Audited
public class InterestDueDate {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String rateType;

  private String additionalProfitRate;

  private Double rate;

  private Date fromDate;

  private Date toDate;

  @Enumerated(EnumType.STRING)
  private PeriodicityEnum periodicity;

  private String comments;

  @ManyToOne
  private InstrumentInfo instrumentInfo;

  private boolean withholdingTaxRateExist;

  private String withholdingTaxRate;


}
