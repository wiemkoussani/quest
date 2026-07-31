package com.africinvest.erp.dto.dashboard;

import com.africinvest.erp.domain.dashboard.CustomGridsterItem;
import com.africinvest.erp.domain.dashboard.DashboardLayoutTemplate;
import com.africinvest.erp.dto.reporting.CustomGridsterItemDto;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DashboardLayoutTemplateDto {

  private Long id;
  private Date creationDate;
  private List<CustomGridsterItemDto> customGridsterItems;

  public DashboardLayoutTemplateDto(DashboardLayoutTemplate dashboardLayoutTemplate) {
    id = dashboardLayoutTemplate.getId();
    creationDate = dashboardLayoutTemplate.getCreationDate();
    customGridsterItems = new ArrayList<>();
    for (CustomGridsterItem customGridsterItem : dashboardLayoutTemplate.getCustomGridsterItems()) {
      customGridsterItems.add(new CustomGridsterItemDto(customGridsterItem));
    }
  }

  public DashboardLayoutTemplateDto() {
  }

  public DashboardLayoutTemplateDto(Long id, Date creationDate,
      List<CustomGridsterItemDto> customGridsterItems) {
    this.id = id;
    this.creationDate = creationDate;
    this.customGridsterItems = customGridsterItems;
  }

  public DashboardLayoutTemplate convert() {
    DashboardLayoutTemplate dashboardLayoutTemplate = new DashboardLayoutTemplate();
    dashboardLayoutTemplate.setId(id);
    dashboardLayoutTemplate.setCreationDate(creationDate);
    List<CustomGridsterItem> customGridsterItems = new ArrayList<>();
    for (CustomGridsterItemDto customGridsterItemDto : this.customGridsterItems) {
      customGridsterItems.add(customGridsterItemDto.convert());
    }

    return dashboardLayoutTemplate;
  }
}
