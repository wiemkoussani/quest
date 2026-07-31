package com.africinvest.erp.domain.company;

import com.africinvest.erp.enumerations.CustomCompanyIndicatorSectionEnum;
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
public class CompanyCustomIndicator {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column
  private Date creationDate;

  @Column
  private String label;

  @Column
  private Double value;

  @ManyToOne(fetch = FetchType.LAZY)
  private Company company;

  @Column(columnDefinition = "varchar(255)")
  @Enumerated(EnumType.STRING)
  private CustomCompanyIndicatorSectionEnum section;

  public CompanyCustomIndicator() {
  }
}
