package com.africinvest.erp.domain.company;

import com.africinvest.erp.domain.dealAndCompanyOpportunity.CompanyOpportunity;
import com.africinvest.erp.domain.parameter.CompanyKeyDateParameter;
import com.africinvest.utils.annotations.RuleEntity;
import com.africinvest.utils.annotations.RuleField;
import java.util.Date;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import jakarta.persistence.*;
import java.util.Date;

@Entity
@Audited
@RuleEntity(show = false)
@Getter
@Setter
public class CompanyKeyDate {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @RuleField
  @Column
  private Date date;

  @ManyToOne(fetch = FetchType.LAZY)
  private Company company;

  @ManyToOne(fetch = FetchType.LAZY)
  @NotAudited
  private CompanyOpportunity companyOpportunity;

  @RuleField(entityName = "value")
  @ManyToOne(fetch = FetchType.LAZY)
  private CompanyKeyDateParameter companyKeyParameter;

  public CompanyKeyDate() {
  }
}
