package com.africinvest.erp.domain.deliverable;

import java.util.HashSet;
import java.util.Set;
import jakarta.persistence.Embeddable;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.Setter;

@Embeddable
@Getter
@Setter
public class SpreadsheetConfiguration {

  @OneToMany
  private Set<CategorySpreadsheetConfiguration> categorySpreadsheetConfigurationList = new HashSet<>();
}
