package com.africinvest.erp.domain.impactData;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.parameter.Parameter;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Audited
@Getter
@Setter
public class ImpactDataIndicator {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  protected Long id;
  @ManyToOne
  private Company company;
  @ManyToOne
  private Parameter financialSector;
  @Column
  private String name;
}
