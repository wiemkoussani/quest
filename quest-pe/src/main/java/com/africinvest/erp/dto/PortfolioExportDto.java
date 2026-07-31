package com.africinvest.erp.dto;

import com.africinvest.erp.dto.crm.ExportVisibilityDto;
import com.africinvest.erp.dto.deal.DealPortfolioFilterDto;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PortfolioExportDto {
  DealPortfolioFilterDto filterDto;
  List<ExportVisibilityDto> exportVisibilityListDto;
}
