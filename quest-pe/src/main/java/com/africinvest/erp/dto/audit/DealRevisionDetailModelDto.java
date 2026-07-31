package com.africinvest.erp.dto.audit;

import com.africinvest.erp.agentic.model.deal.DealDetailsModelDTO;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.util.List;
@NoArgsConstructor
@AllArgsConstructor

public class DealRevisionDetailModelDto {
    DealDetailsModelDTO dealDetails;
    List<RevisionDto> revisions;
}
