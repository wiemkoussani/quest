package com.africinvest.erp.dto.esg;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@NoArgsConstructor

@Getter
@Setter
public class DealEsgDataDto {

    private FicheESGDto fiche;
    private FicheESGParametersDto parameters;

    public DealEsgDataDto(FicheESGDto fiche, FicheESGParametersDto parameters) {
        this.fiche = fiche;
        this.parameters = parameters;
    }
}