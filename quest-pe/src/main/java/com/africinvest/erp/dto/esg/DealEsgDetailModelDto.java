package com.africinvest.erp.dto.esg;

import com.africinvest.erp.agentic.model.deal.DealDetailsModelDTO;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class DealEsgDetailModelDto {
    DealDetailsModelDTO dealDetails;
    FicheESGDto fiche;
    FicheESGParametersDto parameters;
}
