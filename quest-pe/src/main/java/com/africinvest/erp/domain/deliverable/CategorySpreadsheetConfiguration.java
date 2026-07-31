package com.africinvest.erp.domain.deliverable;

import com.africinvest.erp.domain.parameter.Parameter;
import java.util.HashSet;
import java.util.Set;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class CategorySpreadsheetConfiguration {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  @NotNull
  private Parameter templateCategory;

  @ElementCollection
  private Set<Period> identifiers = new HashSet<>();

  @ElementCollection
  private Set<String> hiddenIdentifiers = new HashSet<>();

  @ElementCollection
  @CollectionTable(name = "CategorySpreadsheetConfiguration_hiddenIdenForCompanyPortal", joinColumns = @JoinColumn(name = "CategorySpreadsheetConfiguration_id", referencedColumnName = "id"))
  private Set<String> hiddenIdentifiersForCompanyPortal = new HashSet<>();

  @ElementCollection
  @CollectionTable(name = "CategorySpreadsheetConfiguration_hiddenIdenForInvestorPortal", joinColumns = @JoinColumn(name = "CategorySpreadsheetConfiguration_id", referencedColumnName = "id"))
  private Set<String> hiddenIdentifiersForInvestorPortal = new HashSet<>();

  @ElementCollection
  @CollectionTable(name = "CategorySpreadsheetConfiguration_disabledIdentifiers", joinColumns = @JoinColumn(name = "CategorySpreadsheetConfiguration_id", referencedColumnName = "id"))
  private Set<String> disabledIdentifiers = new HashSet<>();

  @ManyToMany
  private Set<Template> customAffectationTemplates = new HashSet<>();


  protected CategorySpreadsheetConfiguration() {
  }

  public CategorySpreadsheetConfiguration(Parameter templateCategory) {
    this.templateCategory = templateCategory;
  }
}
