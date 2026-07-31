package com.africinvest.erp.dto.parameter.configurationTree;

import com.africinvest.erp.dto.company.CompanyKeyDateParameterDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.parameter.OtherParameterDto;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;

@Getter
@Setter
@NoArgsConstructor
public class DealStructureTreeDto {

    private ArrayList<ParameterDto> icApproval;

    private ArrayList<CompanyKeyDateParameterDto> companyKey;

    private ArrayList<ParameterDto> mainTerms;

    private ArrayList<OtherParameterDto> dealInfoParams;

    private ArrayList<OtherParameterDto> companyProfileParams;

    private ArrayList<ParameterDto> KeyFigures;

    private ArrayList<ParameterDto> valuationAtEntry;

    private ArrayList<ParameterDto> cashInCashOut;
}
