package com.africinvest.erp.domain.impactData;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.parameter.Currency;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.EntryOrExitEnum;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Inheritance(strategy = InheritanceType.TABLE_PER_CLASS)
@Audited
@Getter
@Setter
public class ImpactData {

  @Id
  @GeneratedValue(
      generator = "ImpactDataSequence",
      strategy = GenerationType.SEQUENCE
  )
  @SequenceGenerator(
      name = "ImpactDataSequence",
      allocationSize = 10
  )
  protected Long id;
  @Column
  private Date creationDate;
  @ManyToOne
  private Currency currency;
  @ManyToOne
  private Company company;
  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private EntryOrExitEnum entryOrExit;
  @ManyToOne
  private Parameter financialSector;
  @ManyToMany(targetEntity = ImpactDataIndicatorValue.class)
  @JoinTable(name = "IMPACT_INDICATOR", joinColumns = @JoinColumn(name = "IMPACT_ID", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "INDICATOR_ID", referencedColumnName = "id"))
  private List<ImpactDataIndicatorValue> otherIndicators = new ArrayList<ImpactDataIndicatorValue>();

  @ManyToMany(targetEntity = ImpactAccidents.class)
  //@JoinTable(name = "IMPACT_ACCIDENTS", joinColumns = @JoinColumn(name = "IMPACT_ID",
  //referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "ACCIDENT_ID", referencedColumnName = "id"))
  private List<ImpactAccidents> impactAccidents = new ArrayList<ImpactAccidents>();

  @Column
  private Integer year;
}
