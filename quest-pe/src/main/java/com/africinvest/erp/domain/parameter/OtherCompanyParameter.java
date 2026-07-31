package com.africinvest.erp.domain.parameter;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.enumerations.ParameterSectionEnum;
import java.util.Date;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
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
public class OtherCompanyParameter {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Date creationDate;

  @Column
  private String value;

  @ManyToOne(fetch = FetchType.LAZY)
  private Company company;

  @ManyToOne(fetch = FetchType.LAZY)
  private OtherParameter otherParameter;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private ParameterSectionEnum section;

  public OtherCompanyParameter() {
  }
}
