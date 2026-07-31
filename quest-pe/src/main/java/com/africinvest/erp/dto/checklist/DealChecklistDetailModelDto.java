package com.africinvest.erp.dto.checklist;

import com.africinvest.erp.agentic.model.deal.DealDetailsModelDTO;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.util.List;
@AllArgsConstructor
@NoArgsConstructor

public class DealChecklistDetailModelDto {
    DealDetailsModelDTO dealDetails;
    List<BriefChecklistInstanceDto> checklists;
}
