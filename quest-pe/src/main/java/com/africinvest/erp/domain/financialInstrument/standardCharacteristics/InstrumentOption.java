package com.africinvest.erp.domain.financialInstrument.standardCharacteristics;


import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.financialInstrument.InstrumentInfo;
import com.africinvest.erp.enumerations.OptionTypeEnum;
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
public class InstrumentOption {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private Date fromDate;

  private Date toDate;

  private String issuer;

  @Enumerated(EnumType.STRING)
  private OptionTypeEnum optionType;

  private String calculationFormula;

  @ManyToOne
  private AfricinvestEntity optionCounterParty;
  @ManyToOne
  private InstrumentInfo instrumentInfo;


}
