package com.africinvest.erp.dto.reporting;

import com.africinvest.erp.domain.dashboard.FinancialDashboardMetric;
import lombok.Getter;
import lombok.Setter;
import org.json.JSONArray;
import org.json.JSONObject;

@Getter
@Setter
public class FinancialDashboardMetricDto {

  private Long companyId;
  private Long templateInstanceId;
  private String key;
  private String companyName;
  private String templateName;
  private String metricName;

  public FinancialDashboardMetricDto() {
  }

  public FinancialDashboardMetricDto(FinancialDashboardMetric financialDashboardMetric) {
    this.companyId = financialDashboardMetric.getCompany().getId();
    this.templateInstanceId = financialDashboardMetric.getTemplateInstance().getId();
    this.key = financialDashboardMetric.getMetricKey();
    this.companyName = financialDashboardMetric.getCompany().getShortName();
    this.templateName = financialDashboardMetric.getTemplateInstance().getTemplate().getName();
    JSONObject definition = new JSONObject(
        financialDashboardMetric.getTemplateInstance().getRepresentation());
    JSONArray array = definition.getJSONArray("components");
    for (int i = 0; i < array.length(); i++) {
      JSONArray componentList = array.getJSONObject(i).getJSONArray("components");
      for (int j = 0; j < componentList.length(); j++) {
        if (componentList.getJSONObject(j).getString("key").equalsIgnoreCase(this.key)) {
          this.metricName = componentList.getJSONObject(j).getString("label");
        }
      }
    }
  }
}
