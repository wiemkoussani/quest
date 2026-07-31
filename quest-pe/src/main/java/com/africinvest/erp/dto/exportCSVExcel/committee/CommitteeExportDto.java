package com.africinvest.erp.dto.exportCSVExcel.committee;

import com.africinvest.erp.dto.committee.CommitteeFilterDto;
import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.exportCSVExcel.GenericExport.IExport;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CommitteeExportDto implements IExport<CommitteeFilterDto, ExportVisibilityDto> {
  CommitteeFilterDto filterDto;
  List<ExportVisibilityDto> exportVisibilityListDto;
}
