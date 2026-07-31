package com.africinvest.erp.dto.company;

import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.parameter.GICSDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
public class CompanyProfileDto {

    private Long id;
    private String name;
    private List<GICSDto> sectors;
    private List<LocationDto> countries;
    private OfficeDto office;
    private List<FundNameDto> funds;
    private String description;
    private List<GICSDto> sector;
    private List<GICSDto> groupIndustry;

    private List<GICSDto> industry;

    private List<GICSDto> subIndustry;


}
