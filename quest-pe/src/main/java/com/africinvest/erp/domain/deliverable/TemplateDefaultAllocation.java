package com.africinvest.erp.domain.deliverable;

import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.enumerations.TemplateAllocationStrategyEnum;
import java.util.HashSet;
import java.util.Set;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class TemplateDefaultAllocation {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  private Parameter categoryParam;

  @ManyToMany
  private Set<Template> customAffectationTemplates = new HashSet<>();

  @Enumerated(EnumType.STRING)
  private TemplateAllocationStrategyEnum defaultStrategy;
}
