package com.africinvest.erp.domain.financialInstrument.standardCharacteristics;

import com.africinvest.erp.domain.financialInstrument.InstrumentInfo;
import java.util.List;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Getter
@Setter
@Audited
public class ConversionTerms {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String comments;

  @ElementCollection(fetch = FetchType.LAZY)
  private List<String> terms;

  @OneToOne
  private InstrumentInfo instrumentInfo;


}
