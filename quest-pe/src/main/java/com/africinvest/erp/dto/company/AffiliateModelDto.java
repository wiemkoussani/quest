package com.africinvest.erp.dto.company;

import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
@Getter
@Setter
@AllArgsConstructor


public class AffiliateModelDto {
    private String activity;

    private List<AfricinvestEntityDto> boardRepresentatives;

    private Double hold;

    private AfricinvestEntityDto name;

    public AffiliateModelDto() {
        super();
        this.boardRepresentatives = new ArrayList<AfricinvestEntityDto>();
    }
}
