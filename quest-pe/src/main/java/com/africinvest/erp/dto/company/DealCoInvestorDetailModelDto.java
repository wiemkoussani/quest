package com.africinvest.erp.dto.company;

import com.africinvest.erp.agentic.model.deal.CoInvestorModelDTO;
import com.africinvest.erp.agentic.model.deal.DealDetailsModelDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Set;
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class DealCoInvestorDetailModelDto {
    DealDetailsModelDTO dealDetails;
    Set<CoInvestorModelDTO> coInvestors;
}
