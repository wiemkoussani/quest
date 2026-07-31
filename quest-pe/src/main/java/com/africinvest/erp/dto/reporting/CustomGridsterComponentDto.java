package com.africinvest.erp.dto.reporting;

import com.africinvest.erp.domain.dashboard.CustomGridsterComponent;
import com.africinvest.erp.domain.dashboard.FinancialChartsDefinition;
import com.africinvest.erp.domain.dashboard.FinancialDashboardMetric;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CustomGridsterComponentDto extends CustomGridsterItemDto {

  private String key;
  private List<FinancialChartsDefinitionDto> data;

  public CustomGridsterComponentDto(CustomGridsterComponent customGridsterComponent) {
    super(customGridsterComponent);
    this.key = customGridsterComponent.getKey();
    this.data = new ArrayList<FinancialChartsDefinitionDto>();
    if (customGridsterComponent.getChartsDefinition() != null) {
      for (FinancialChartsDefinition aConfig : customGridsterComponent.getChartsDefinition()) {
        FinancialChartsDefinitionDto aFinancialChartsDefinitionDto = new FinancialChartsDefinitionDto();
        aFinancialChartsDefinitionDto.setChartType(aConfig.getChartType().toString());
        for (FinancialDashboardMetric aFinancialDashboardMetric : aConfig.getMetrics()) {
          aFinancialChartsDefinitionDto.getMetrics()
              .add(new FinancialDashboardMetricDto(aFinancialDashboardMetric));
        }
        this.data.add(aFinancialChartsDefinitionDto);
      }
    }
  }

  public CustomGridsterComponentDto() {
    super();
  }

  public CustomGridsterComponent convert() {
    CustomGridsterComponent customGridsterComponent = new CustomGridsterComponent();
    customGridsterComponent.setId(getId());
    customGridsterComponent.setX(getX());
    customGridsterComponent.setY(getY());
    customGridsterComponent.setRows(getRows());
    customGridsterComponent.setCols(getCols());
    customGridsterComponent.setKey(getKey());
    return customGridsterComponent;
  }
}
