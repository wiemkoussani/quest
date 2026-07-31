package com.africinvest.erp.dto.company;

import com.africinvest.erp.dto.parameter.GICSDto;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class CompanyGroupIndustryDto {
    private Long predominantSecondarySectorId;

    private List<GICSDto> companyGroupIndustry;
}
