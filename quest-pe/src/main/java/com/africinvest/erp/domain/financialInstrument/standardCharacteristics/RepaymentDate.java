package com.africinvest.erp.domain.financialInstrument.standardCharacteristics;


import com.africinvest.erp.domain.financialInstrument.InstrumentInfo;
import com.africinvest.erp.enumerations.AmortizationTypeEnum;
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
public class RepaymentDate {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Enumerated(EnumType.STRING)
  private AmortizationTypeEnum amortizationType;

  @Enumerated(EnumType.STRING)
  private PeriodicityEnum periodicityEnum;

  private Date fromDate;

  private Date toDate;

  private Date gracePeriodFromDate;

  private Date gracePeriodToDate;

  private String comments;

  private String kpi;

  private String specifyCriteria;

  @ManyToOne
  private InstrumentInfo instrumentInfo;


}
