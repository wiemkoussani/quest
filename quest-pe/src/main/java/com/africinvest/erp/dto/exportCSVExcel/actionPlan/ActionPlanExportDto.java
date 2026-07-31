package com.africinvest.erp.dto.exportCSVExcel.actionPlan;

import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.esg.ESGActionPlanFilterDto;
import com.africinvest.erp.dto.exportCSVExcel.GenericExport.IExport;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class ActionPlanExportDto implements IExport<ESGActionPlanFilterDto, ExportVisibilityDto> {
  ESGActionPlanFilterDto filterDto;
  List<ExportVisibilityDto> exportVisibilityListDto;
}
