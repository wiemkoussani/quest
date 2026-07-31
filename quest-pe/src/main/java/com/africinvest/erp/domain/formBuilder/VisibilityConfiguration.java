package com.africinvest.erp.domain.formBuilder;

import com.africinvest.erp.domain.complianceRule.ComplianceRule;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;

@Entity
@Getter
@Setter
@Audited
public class VisibilityConfiguration {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @OneToOne(mappedBy = "visibilityConfiguration")
  private CustomField customField;

  private Boolean visibility;

  @ManyToOne
  private ComplianceRule visibilityRule;

  @Column(columnDefinition = "boolean default false")
  private Boolean dynamicField;

}
