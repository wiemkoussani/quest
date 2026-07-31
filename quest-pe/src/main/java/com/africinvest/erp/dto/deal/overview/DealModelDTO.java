package com.africinvest.erp.dto.deal.overview;

import com.africinvest.erp.dto.deal.DealFinancialStructureDTO;
import com.africinvest.erp.dto.deal.ValuationAtEntryDTO;
import com.africinvest.erp.dto.deal.ValuationKeyFiguresDTO;
import com.africinvest.erp.dto.deliverables.MetricsPeriodSummary;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DealModelDTO {
    private DealDataModelDto dealData;
    private List<MetricsPeriodSummary> metrics;
    private List<ValuationAtEntryDTO> valuationAtEntry;
    private List<ValuationKeyFiguresDTO> valuationKeyFigures;
    private List<DealFinancialStructureDTO> dealFinancialStructureDTO;

}
