package com.africinvest.erp.dto.deliverables;

import com.africinvest.erp.domain.deliverable.TemplatePeriod;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TemplatePeriodsTemplatesVisibility {

  private List<TemplatePeriod> templatePeriods;
  private boolean forcedVisibilityRule;
  private boolean overrideable;
  private boolean replaceable;

  public TemplatePeriodsTemplatesVisibility() {
    this.templatePeriods = new ArrayList<TemplatePeriod>();
    forcedVisibilityRule = false;
    this.overrideable = false;
    this.replaceable = false;
  }
}
