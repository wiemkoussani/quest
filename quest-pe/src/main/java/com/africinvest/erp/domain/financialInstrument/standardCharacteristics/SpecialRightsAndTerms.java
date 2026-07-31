package com.africinvest.erp.domain.financialInstrument.standardCharacteristics;


import com.africinvest.erp.domain.financialInstrument.InstrumentInfo;
import jakarta.persistence.Entity;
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
public class SpecialRightsAndTerms {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String specialRightType;
  private String specialRightComment;

  private String specialTermType;
  private String specialTermComment;
  @ManyToOne
  private InstrumentInfo instrumentInfo;


}
