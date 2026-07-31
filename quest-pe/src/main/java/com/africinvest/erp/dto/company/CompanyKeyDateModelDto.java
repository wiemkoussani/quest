package com.africinvest.erp.dto.company;


import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class CompanyKeyDateModelDto {


    private Date date;

    private CompanyDto company;

    private CompanyKeyDateParameterDto companyKeyParameter;

    public CompanyKeyDateModelDto() {
    }
}

