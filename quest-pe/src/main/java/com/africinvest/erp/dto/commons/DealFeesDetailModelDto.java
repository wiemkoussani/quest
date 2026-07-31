package com.africinvest.erp.dto.commons;

import com.africinvest.erp.agentic.model.deal.DealDetailsModelDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor

public class DealFeesDetailModelDto {
    DealDetailsModelDTO dealDetails;
    List<FeesDto> fees;
}
